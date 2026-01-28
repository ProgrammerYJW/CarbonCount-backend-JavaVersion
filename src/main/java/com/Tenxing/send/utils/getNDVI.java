package com.Tenxing.send.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.core.type.TypeReference;
import java.io.*;
import java.nio.file.Files;
import java.util.*;

public class getNDVI {

//    //本地开发环境配置
//    private static final String PYTHON_SCRIPT_PATH = "C:\\Users\\HP\\Desktop\\scripts\\extract_ndvi_ts.py";
//    private static final String WORKING_DIRECTORY = "C:\\Users\\HP\\Desktop\\scripts";
//    private static final String PYTHON_EXECUTABLE = "D:\\python\\python.exe";
//    服务器开发环境配置
    private static final String PYTHON_SCRIPT_PATH = "/var/www/carbon_count/scripts/extract_ndvi_ts.py";
    private static final String WORKING_DIRECTORY = "/var/www/carbon_count/scripts";
    private static final String PYTHON_EXECUTABLE = "/opt/carboncount/venv/bin/python";

    private Map<String, Object> result = new HashMap<>();

    public boolean getNDVIfromFile(String location) {
        try {
            System.out.println("开始处理NDVI请求...");
            System.out.println("接收到NDVI请求，location: " + location);

            // 1. 转换为GeoJSON
            String geoJson = convertToGeoJson(location);
            System.out.println("生成的GeoJSON: " + geoJson);

            // 2. 创建临时文件
            File tempFile = File.createTempFile("ndvi_", ".json");
            try {
                // 修复：使用更可靠的文件写入方式
                writeFileWithSync(tempFile, geoJson);

                // 验证文件内容
                long fileSize = tempFile.length();
                System.out.println("创建临时文件: " + tempFile.getAbsolutePath());
                System.out.println("文件大小: " + fileSize + " bytes");

                if (fileSize == 0) {
                    throw new IOException("文件写入失败，内容为空");
                }

                // 读取并验证文件内容
                String fileContent = new String(Files.readAllBytes(tempFile.toPath()), "UTF-8");
                System.out.println("文件实际内容: " + fileContent);
                System.out.println("内容长度: " + fileContent.length());

                if (fileContent.trim().isEmpty()) {
                    throw new IOException("文件内容验证失败：写入后内容为空");
                }

                // 3. 调用Python脚本，传递临时文件路径
                Object pythonResult = callPythonScript(tempFile.getAbsolutePath());

                // 4. 处理结果
                if (pythonResult instanceof Map) {
                    Map<?, ?> resultMap = (Map<?, ?>) pythonResult;
                    if (resultMap.containsKey("error")) {
                        result.put("success", false);
                        result.put("error", resultMap.get("error"));
                        return false;
                    }
                }

                // 5. 成功返回数据
                result.put("success", true);
                result.put("data", pythonResult);
                return true;

            } finally {
                // 清理临时文件
                if (tempFile.exists()) {
                    tempFile.delete();
                }
            }

        } catch (Exception e) {
            System.err.println("处理NDVI数据时发生错误: " + e.getMessage());
            result.put("success", false);
            result.put("error", "Java端处理异常: " + e.getMessage());
            return false;
        }
    }

    /**
     * 修复：可靠的文件写入方法
     */
    private void writeFileWithSync(File file, String content) throws IOException {
        // 方法1：使用FileOutputStream确保同步
        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter writer = new OutputStreamWriter(fos, "UTF-8")) {
            writer.write(content);
            writer.flush();
            fos.getFD().sync(); // 强制同步到磁盘
        }

        // 方法2：备用方案，使用Files.write
        // Files.write(file.toPath(), content.getBytes("UTF-8"));
    }

    /**
     * 调用Python脚本，传递文件路径
     */
    private Object callPythonScript(String filePath) throws Exception {
        Process process = null;
        BufferedReader reader = null;
        BufferedReader errorReader = null;

        try {
            System.out.println("调用Python脚本，文件参数: " + filePath);

            // 验证文件存在且可读
            File inputFile = new File(filePath);
            if (!inputFile.exists() || !inputFile.canRead()) {
                Map<String, String> errorResult = new HashMap<>();
                errorResult.put("error", "输入文件不可访问: " + filePath);
                return errorResult;
            }

            // 构建命令
            ProcessBuilder pb = new ProcessBuilder(
                    PYTHON_EXECUTABLE,
                    PYTHON_SCRIPT_PATH,
                    filePath
            );

            // 设置工作目录
            pb.directory(new File(WORKING_DIRECTORY));

            // 设置编码环境变量
            Map<String, String> env = pb.environment();
            env.put("PYTHONIOENCODING", "utf-8");
            env.put("LANG", "en_US.UTF-8");

            // 启动进程
            process = pb.start();

            // 读取输出
            reader = new BufferedReader(new InputStreamReader(process.getInputStream(), "UTF-8"));
            StringBuilder output = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                output.append(line);
                System.out.println("Python原始输出: " + line);
            }

            // 读取错误
            errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream(), "UTF-8"));
            StringBuilder errorOutput = new StringBuilder();

            while ((line = errorReader.readLine()) != null) {
                errorOutput.append(line);
                System.err.println("Python错误输出: " + line);
            }

            // 等待进程结束
            int exitCode = process.waitFor();
            System.out.println("Python脚本退出码: " + exitCode);

            String jsonOutput = output.toString();
            System.out.println("Python返回的JSON: " + jsonOutput);

            if (exitCode != 0 || jsonOutput.trim().isEmpty()) {
                String errorMsg = errorOutput.toString();
                if (errorMsg.trim().isEmpty()) {
                    errorMsg = "Python脚本执行失败，退出码: " + exitCode;
                }

                Map<String, String> errorResult = new HashMap<>();
                errorResult.put("error", errorMsg);
                return errorResult;
            }

            // 解析结果
            ObjectMapper mapper = new ObjectMapper();

            try {
                // 首先尝试解析为List（Python成功时返回的是数组）
                return mapper.readValue(jsonOutput, new TypeReference<List<Map<String, Object>>>() {});
            } catch (Exception e1) {
                try {
                    // 如果解析List失败，尝试解析为Map（Python返回错误时是对象）
                    return mapper.readValue(jsonOutput, new TypeReference<Map<String, Object>>() {});
                } catch (Exception e2) {
                    Map<String, String> errorResult = new HashMap<>();
                    errorResult.put("error", "无法解析Python返回的JSON: " + e2.getMessage());
                    return errorResult;
                }
            }

        } finally {
            // 清理资源
            if (reader != null) {
                try { reader.close(); } catch (IOException e) { }
            }
            if (errorReader != null) {
                try { errorReader.close(); } catch (IOException e) { }
            }
            if (process != null) {
                process.destroy();
            }
        }
    }

    /**
     * 将location字符串转换为GeoJSON格式
     */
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