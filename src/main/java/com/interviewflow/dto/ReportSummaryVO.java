package com.interviewflow.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReportSummaryVO {
    private Long sessionId;
    private String targetPosition;
    private String difficulty;
    private Integer scoreTotal;
    private Integer messageCount;
    private LocalDateTime createdAt;
}
