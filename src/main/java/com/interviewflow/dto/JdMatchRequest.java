package com.interviewflow.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class JdMatchRequest {
    @NotNull(message = "简历ID不能为空")
    private Long resumeId;
    private String jdText;
    private String jdUrl;
}
