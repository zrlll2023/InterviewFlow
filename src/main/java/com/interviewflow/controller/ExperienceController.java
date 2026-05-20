package com.interviewflow.controller;

import com.interviewflow.common.Result;
import com.interviewflow.dto.ExperienceCreateRequest;
import com.interviewflow.dto.ExperienceUpdateRequest;
import com.interviewflow.dto.ExperienceVO;
import com.interviewflow.service.ExperienceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "面经知识库")
@RestController
@RequestMapping("/api/experiences")
public class ExperienceController {

    private final ExperienceService experienceService;

    public ExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    @Operation(summary = "新增面经")
    @PostMapping
    public Result<ExperienceVO> create(@Valid @RequestBody ExperienceCreateRequest request) {
        return Result.success(experienceService.create(request));
    }

    @Operation(summary = "获取所有面经")
    @GetMapping
    public Result<List<ExperienceVO>> list() {
        return Result.success(experienceService.list());
    }

    @Operation(summary = "更新面经")
    @PutMapping("/{id}")
    public Result<ExperienceVO> update(@PathVariable Long id, @Valid @RequestBody ExperienceUpdateRequest request) {
        return Result.success(experienceService.update(id, request));
    }

    @Operation(summary = "删除面经")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        experienceService.delete(id);
        return Result.success();
    }
}
