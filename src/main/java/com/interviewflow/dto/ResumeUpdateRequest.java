package com.interviewflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResumeUpdateRequest {
    @NotBlank(message = "简历名称不能为空")
    private String title;
    @NotBlank(message = "简历内容不能为空")
    private String content;
}
