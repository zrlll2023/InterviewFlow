package com.interviewflow.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class JdMatchHistoryDetailVO {
    private Long id;
    private String title;
    private String resumeTitle;
    private String jdText;
    private String jdUrl;
    private Integer matchScore;
    private List<String> weaknesses;
    private List<String> strengths;
    private List<String> recommendations;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
