package com.interviewflow.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class InterviewStartRequest {
    @NotNull(message = "简历ID不能为空")
    private Long resumeId;
    private String targetPosition;
    private String jdText;
    private List<Long> experienceIds;
    private String difficulty;
}
