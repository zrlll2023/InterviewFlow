package com.interviewflow.dto;

import lombok.Data;

@Data
public class AiTestRequest {
    private String baseUrl;
    private String apiKey;
    private String model;
}
