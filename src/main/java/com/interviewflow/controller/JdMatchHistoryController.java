package com.interviewflow.controller;

import com.interviewflow.common.Result;
import com.interviewflow.dto.JdMatchHistoryDetailVO;
import com.interviewflow.dto.JdMatchHistoryUpdateRequest;
import com.interviewflow.dto.JdMatchHistoryVO;
import com.interviewflow.service.JdMatchHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "JD匹配历史")
@RestController
@RequestMapping("/api/jd/history")
public class JdMatchHistoryController {

    private final JdMatchHistoryService jdMatchHistoryService;

    public JdMatchHistoryController(JdMatchHistoryService jdMatchHistoryService) {
        this.jdMatchHistoryService = jdMatchHistoryService;
    }

    @Operation(summary = "保存匹配结果")
    @PostMapping
    public Result<JdMatchHistoryVO> saveMatch(@RequestBody Map<String, Object> request) {
        Long resumeId = Long.valueOf(request.get("resumeId").toString());
        String jdText = request.get("jdText") != null ? request.get("jdText").toString() : null;
        String jdUrl = request.get("jdUrl") != null ? request.get("jdUrl").toString() : null;
        Integer matchScore = request.get("matchScore") != null ? Integer.valueOf(request.get("matchScore").toString()) : null;

        @SuppressWarnings("unchecked")
        List<String> weaknesses = (List<String>) request.get("weaknesses");
        @SuppressWarnings("unchecked")
        List<String> strengths = (List<String>) request.get("strengths");
        @SuppressWarnings("unchecked")
        List<String> recommendations = (List<String>) request.get("recommendations");

        return Result.success(jdMatchHistoryService.saveMatch(resumeId, jdText, jdUrl, matchScore, weaknesses, strengths, recommendations));
    }

    @Operation(summary = "获取匹配历史列表")
    @GetMapping
    public Result<List<JdMatchHistoryVO>> list() {
        return Result.success(jdMatchHistoryService.listByUser());
    }

    @Operation(summary = "获取匹配详情")
    @GetMapping("/{id}")
    public Result<JdMatchHistoryDetailVO> getDetail(@PathVariable Long id) {
        return Result.success(jdMatchHistoryService.getDetail(id));
    }

    @Operation(summary = "更新匹配记录")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody JdMatchHistoryUpdateRequest request) {
        jdMatchHistoryService.update(id, request.getTitle(), request.getJdUrl());
        return Result.success();
    }

    @Operation(summary = "删除匹配记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        jdMatchHistoryService.delete(id);
        return Result.success();
    }
}
