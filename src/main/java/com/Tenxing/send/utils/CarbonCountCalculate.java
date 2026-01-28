package com.Tenxing.send.utils;

import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.core.type.TypeReference;
import java.io.*;
import java.nio.file.Files;
import java.util.*;

public class CarbonCountCalculate {

    // 服务器路径配置
    private static final String PYTHON_SCRIPT_PATH = "/var/www/carbon_count/scripts/extract_net_carbon_emission.py";
    private static final String WORKING_DIRECTORY = "/var/www/carbon_count/scripts";
    private static final String PYTHON_EXECUTABLE = "/opt/carboncount/venv/bin/python";
    //本地开发环境配置
//    private static final String PYTHON_SCRIPT_PATH = "C:\\Users\\HP\\Desktop\\scripts\\extract_net_carbon_emission.py";
//    private static final String WORKING_DIRECTORY = "C:\\Users\\HP\\Desktop\\scripts";
//    private static final String PYTHON_EXECUTABLE = "D:\\python\\python.exe";
    private Map<String, Object> result = new HashMap<>();

    public boolean getCarbonCount(String location) {
        try {
            System.out.println("开始处理净碳排放量请求...");

            // 1. 转换为GeoJSON
            String geoJson = convertToGeoJson(location);

            // 2. 创建临时文件
            File tempFile = File.createTempFile("carbon_", ".json");
            try {
                // 写入JSON到临时文件
                Files.write(tempFile.toPath(), geoJson.getBytes("UTF-8"));
                System.out.println("创建临时文件: " + tempFile.getAbsolutePath());

                // 3. 调用Python脚本，传递临时文件路径
                Object pythonResult = callPythonScript(tempFile.getAbsolutePath());

                // 4. 处理结果
                if (pythonResult instanceof Map) {
                    Map<?, ?> resultMap = (Map<?, ?>) pythonResult;
                    if (resultMap.containsKey("error")) {
                        result.put("success", false);
                        result.put("error", resultMap.get("error"));
                        return false;
                    } else {
                        result.put("success", true);
                        result.put("data", resultMap);
                        return true;
                    }
                } else {
                    result.put("success", false);
                    result.put("error", "Python返回了未知格式的数据");
                    return false;
                }

            } finally {
                tempFile.delete();
            }

        } catch (Exception e) {
            System.err.println("处理净碳排放量数据时发生错误: " + e.getMessage());
            result.put("success", false);
            result.put("error", "Java端处理异常: " + e.getMessage());
            return false;
        }
    }

    private Object callPythonScript(String filePath) throws Exception {
        Process process = null;
        BufferedReader reader = null;
        BufferedReader errorReader = null;

        try {
            System.out.println("调用Python脚本，文件参数: " + filePath);

            ProcessBuilder pb = new ProcessBuilder(
                    PYTHON_EXECUTABLE,
                    PYTHON_SCRIPT_PATH,
                    filePath
            );

            pb.directory(new File(WORKING_DIRECTORY));
            Map<String, String> env = pb.environment();
            env.put("PYTHONIOENCODING", "utf-8");

            process = pb.start();

            reader = new BufferedReader(new InputStreamReader(process.getInputStream(), "UTF-8"));
            StringBuilder output = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                output.append(line);
                System.out.println("Python原始输出: " + line);
            }

            errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream(), "UTF-8"));
            StringBuilder errorOutput = new StringBuilder();

            while ((line = errorReader.readLine()) != null) {
                errorOutput.append(line);
                System.err.println("Python错误输出: " + line);
            }

            int exitCode = process.waitFor();
            System.out.println("Python脚本退出码: " + exitCode);

            String jsonOutput = output.toString();
            System.out.println("Python返回的JSON: " + jsonOutput);

            if (exitCode != 0 || jsonOutput.trim().isEmpty()) {
                String errorMsg = errorOutput.toString();
                if (errorMsg.trim().isEmpty()) {
                    errorMsg = "Python脚本执行失败，没有返回数据";
                }
                Map<String, String> errorResult = new HashMap<>();
                errorResult.put("error", errorMsg);
                return errorResult;
            }

            // 修复JSON解析：处理NaN值
            ObjectMapper mapper = new ObjectMapper();

            // 首先尝试直接解析
            try {
                return mapper.readValue(jsonOutput, new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                // 如果失败，尝试替换NaN为null
                try {
                    String sanitizedJson = jsonOutput.replace("NaN", "null");
                    return mapper.readValue(sanitizedJson, new TypeReference<Map<String, Object>>() {});
                } catch (Exception e2) {
                    // 如果仍然失败，尝试启用非数字特性
                    try {
                        mapper.configure(JsonReadFeature.ALLOW_NON_NUMERIC_NUMBERS.mappedFeature(), true);
                        return mapper.readValue(jsonOutput, new TypeReference<Map<String, Object>>() {});
                    } catch (Exception e3) {
                        Map<String, String> errorResult = new HashMap<>();
                        errorResult.put("error", "无法解析Python返回的JSON: " + e3.getMessage());
                        return errorResult;
                    }
                }
            }

        } finally {
            if (reader != null) try { reader.close(); } catch (IOException e) { }
            if (errorReader != null) try { errorReader.close(); } catch (IOException e) { }
            if (process != null) process.destroy();
        }
    }

    private String convertToGeoJson(String location) throws Exception {
        try {
            String[] coordinatePairs = location.split(";");
            if (coordinatePairs.length < 3) {
                throw new IllegalArgumentException("至少需要3个点来定义多边形");
            }

            ObjectMapper mapper = new ObjectMapper();
            ObjectNode geoJson = mapper.createObjectNode();
            geoJson.put("type", "Polygon");

            ArrayNode coordinates = mapper.createArrayNode();
            ArrayNode polygonRing = mapper.createArrayNode();

            for (String pair : coordinatePairs) {
                String[] lonLat = pair.split(",");
                if (lonLat.length != 2) {
                    throw new IllegalArgumentException("坐标格式错误，应为'经度,纬度'");
                }

                double lon = Double.parseDouble(lonLat[0].trim());
                double lat = Double.parseDouble(lonLat[1].trim());

                ArrayNode point = mapper.createArrayNode();
                point.add(lon);
                point.add(lat);
                polygonRing.add(point);
            }

            // 确保闭合
            String[] firstPoint = coordinatePairs[0].split(",");
            double firstLon = Double.parseDouble(firstPoint[0].trim());
            double firstLat = Double.parseDouble(firstPoint[1].trim());

            String[] lastPoint = coordinatePairs[coordinatePairs.length - 1].split(",");
            double lastLon = Double.parseDouble(lastPoint[0].trim());
            double lastLat = Double.parseDouble(lastPoint[1].trim());

            if (Math.abs(firstLon - lastLon) > 0.000001 || Math.abs(firstLat - lastLat) > 0.000001) {
                ArrayNode closingPoint = mapper.createArrayNode();
                closingPoint.add(firstLon);
                closingPoint.add(firstLat);
                polygonRing.add(closingPoint);
            }

            coordinates.add(polygonRing);
            geoJson.set("coordinates", coordinates);

            return mapper.writeValueAsString(geoJson);

        } catch (Exception e) {
            throw new Exception("转换GeoJSON失败: " + e.getMessage(), e);
        }
    }

    public Map<String, Object> getResult() {
        return result;
    }
}