package com.interviewflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ExperienceCreateRequest {
    @NotBlank(message = "公司名称不能为空")
    private String company;
    @NotBlank(message = "岗位方向不能为空")
    private String position;
    private String tags;
    @NotBlank(message = "面经内容不能为空")
    private String content;
}
