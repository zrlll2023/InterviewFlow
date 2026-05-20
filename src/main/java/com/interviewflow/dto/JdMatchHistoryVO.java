package com.interviewflow.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class JdMatchHistoryVO {
    private Long id;
    private String title;
    private String resumeTitle;
    private Integer matchScore;
    private String jdUrl;
    private LocalDateTime createdAt;
}
