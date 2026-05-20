package com.interviewflow.dto;

import lombok.Data;

@Data
public class InterviewStartResponse {
    private Long sessionId;
    private String firstQuestion;
}
