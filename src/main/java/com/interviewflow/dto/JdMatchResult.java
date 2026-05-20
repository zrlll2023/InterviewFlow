package com.interviewflow.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;
import java.util.List;

@Data
public class JdMatchResult {
    @JSONField(name = "match_score")
    private Integer matchScore;
    private List<String> weaknesses;
    private List<String> strengths;
    private List<String> recommendations;
}
