package com.interviewflow.dto;

import lombok.Data;

@Data
public class ChatResponse {
    private Long sessionId;
    private String nextQuestion;
    private Boolean isFinished;
}
