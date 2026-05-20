package com.interviewflow.controller;

import com.interviewflow.common.Result;
import com.interviewflow.dto.*;
import com.interviewflow.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Tag(name = "AI模拟面试")
@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @Operation(summary = "开始模拟面试")
    @PostMapping("/start")
    public Result<InterviewStartResponse> start(@Valid @RequestBody InterviewStartRequest request) {
        return Result.success(interviewService.start(request));
    }

    @Operation(summary = "面试对话（同步）")
    @PostMapping("/chat")
    public Result<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return Result.success(interviewService.chat(request));
    }

    @Operation(summary = "面试对话（SSE流式）")
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@Valid @RequestBody ChatRequest request) {
        return interviewService.chatStream(request);
    }

    @Operation(summary = "结束面试")
    @PostMapping("/finish")
    public Result<FinishResponse> finish(@Valid @RequestBody InterviewFinishRequest request) {
        return Result.success(interviewService.finish(request));
    }
}
