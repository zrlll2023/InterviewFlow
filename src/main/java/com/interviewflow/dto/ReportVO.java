package com.interviewflow.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReportVO {
    private Long id;
    private Long sessionId;
    private Integer scoreTotal;
    private Integer scoreTechnical;
    private Integer scoreLogic;
    private String advantage;
    private String disadvantage;
    private List<FeedbackItem> detailedFeedback;
    private LocalDateTime createdAt;

    @Data
    public static class FeedbackItem {
        private Integer round;
        private String question;
        private String userAnswer;
        private String critique;
        private String recommendedAnswer;
    }
}
