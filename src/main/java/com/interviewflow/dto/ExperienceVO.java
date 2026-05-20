package com.interviewflow.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExperienceVO {
    private Long id;
    private String company;
    private String position;
    private String tags;
    private String content;
    private LocalDateTime createdAt;
}
