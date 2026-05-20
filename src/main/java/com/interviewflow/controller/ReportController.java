package com.interviewflow.controller;

import com.interviewflow.common.Result;
import com.interviewflow.dto.ReportSummaryVO;
import com.interviewflow.dto.ReportVO;
import com.interviewflow.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "面试复盘报告")
@RestController
@RequestMapping("/api/interviews")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(summary = "获取复盘报告列表")
    @GetMapping("/reports")
    public Result<List<ReportSummaryVO>> listReports() {
        return Result.success(reportService.listReports());
    }

    @Operation(summary = "获取复盘报告详情")
    @GetMapping("/report/{sessionId}")
    public Result<ReportVO> getBySessionId(@PathVariable Long sessionId) {
        return Result.success(reportService.getBySessionId(sessionId));
    }

    @Operation(summary = "删除面试记录")
    @DeleteMapping("/report/{sessionId}")
    public Result<Void> deleteReport(@PathVariable Long sessionId) {
        reportService.deleteReport(sessionId);
        return Result.success();
    }
}
