package com.interviewflow.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InterviewFinishRequest {
    @NotNull(message = "会话ID不能为空")
    private Long sessionId;
}
