package com.interviewflow.dto;

import lombok.Data;
import java.util.List;

@Data
public class JdMatchResult {
    private Integer matchScore;
    private List<String> weaknesses;
    private List<String> strengths;
    private List<String> recommendations;
}
