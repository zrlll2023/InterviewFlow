package com.interviewflow.controller;

import com.interviewflow.common.Result;
import com.interviewflow.dto.AiTestRequest;
import com.interviewflow.service.AiClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@Tag(name = "系统管理")
@RestController
@RequestMapping("/api")
public class AiController {

    private final AiClientService aiClientService;

    public AiController(AiClientService aiClientService) {
        this.aiClientService = aiClientService;
    }

    @GetMapping("/")
    public void redirectDoc(HttpServletResponse response) throws IOException {
        response.sendRedirect("/doc.html");
    }

    @Operation(summary = "AI连接测试")
    @PostMapping("/ai/test-connection")
    public Result<Boolean> testConnection(@RequestBody AiTestRequest request) {
        boolean connected = aiClientService.testConnection(
                request.getBaseUrl(), request.getApiKey(), request.getModel());
        return Result.success(connected);
    }

    @Operation(summary = "健康检查")
    @GetMapping("/health")
    public Result<Void> health() {
        return Result.success();
    }
}
