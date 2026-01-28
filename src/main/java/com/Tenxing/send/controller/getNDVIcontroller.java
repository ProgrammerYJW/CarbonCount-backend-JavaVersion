package com.Tenxing.send.controller;

import org.springframework.web.bind.annotation.*;
import com.Tenxing.send.utils.getNDVI;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("api/getNDVI")
public class getNDVIcontroller {

    @PostMapping
    public Map<String, Object> getNDVI(
            @RequestBody Map<String, Object> request

    ) {
        Map<String, Object> result = new HashMap<>();

            try {
                if (request == null || !request.containsKey("location")) {
                    result.put("success", false);
                    result.put("error", "请求必须包含location参数");
                    return result;
                }

                String location = request.get("location").toString().trim();

                if (location.isEmpty()) {
                    result.put("success", false);
                    result.put("error", "location参数不能为空");
                    return result;
                }

                System.out.println("接收到NDVI请求，location: " + location);

                getNDVI getNDVI = new getNDVI();
                boolean success = getNDVI.getNDVIfromFile(location);

                if (success) {
                    // 获取处理结果
                    Map<String, Object> ndviResult = getNDVI.getResult();

                    // 确保返回格式正确
                    if (ndviResult.containsKey("data")) {
                        // 如果data是List，直接返回
                        result.put("success", true);
                        result.put("data", ndviResult.get("data"));
                    } else {
                        // 其他情况，合并所有结果
                        result.putAll(ndviResult);
                    }
                } else {
                    // 处理失败
                    Map<String, Object> ndviResult = getNDVI.getResult();
                    result.put("success", false);
                    if (ndviResult.containsKey("error")) {
                        result.put("error", ndviResult.get("error"));
                    } else {
                        result.put("error", "未知错误");
                    }
                }

            } catch (Exception e) {
                System.err.println("Controller异常: " + e.getMessage());
                result.put("success", false);
                result.put("error", "系统异常: " + e.getMessage());
            }

            return result;
        }
    }
