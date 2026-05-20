package com.interviewflow.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ResumeVO {
    private Long id;
    private String title;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
