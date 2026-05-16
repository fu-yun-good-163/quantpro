package com.quantpro.web;

import com.quantpro.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/** 根路径与健康检查（均位于 {@code /api} 上下文内）。 */
@RestController
public class RootController {

    /** 服务存活与版本号（非统一 ApiResponse 包装，便于裸探测）。 */
    @GetMapping("/")
    public Map<String, Object> root() {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("message", "QuantPro API is running");
        m.put("version", "1.1.0");
        return m;
    }

    /** 健康检查，返回统一 {@link com.quantpro.api.ApiResponse}。 */
    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.ok("up");
    }
}
