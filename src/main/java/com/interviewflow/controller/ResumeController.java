package com.interviewflow.controller;

import com.interviewflow.common.Result;
import com.interviewflow.dto.PdfParseResult;
import com.interviewflow.dto.ResumeCreateRequest;
import com.interviewflow.dto.ResumeUpdateRequest;
import com.interviewflow.dto.ResumeVO;
import com.interviewflow.service.PdfParseService;
import com.interviewflow.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "简历管理")
@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;
    private final PdfParseService pdfParseService;

    public ResumeController(ResumeService resumeService, PdfParseService pdfParseService) {
        this.resumeService = resumeService;
        this.pdfParseService = pdfParseService;
    }

    @Operation(summary = "创建简历")
    @PostMapping
    public Result<ResumeVO> create(@Valid @RequestBody ResumeCreateRequest request) {
        return Result.success(resumeService.create(request));
    }

    @Operation(summary = "获取用户所有简历")
    @GetMapping
    public Result<List<ResumeVO>> list() {
        return Result.success(resumeService.list());
    }

    @Operation(summary = "获取简历详情")
    @GetMapping("/{id}")
    public Result<ResumeVO> getById(@PathVariable Long id) {
        return Result.success(resumeService.getById(id));
    }

    @Operation(summary = "更新简历")
    @PutMapping("/{id}")
    public Result<ResumeVO> update(@PathVariable Long id, @Valid @RequestBody ResumeUpdateRequest request) {
        return Result.success(resumeService.update(id, request));
    }

    @Operation(summary = "删除简历")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resumeService.delete(id);
        return Result.success();
    }

    @Operation(summary = "上传PDF简历解析")
    @PostMapping("/parse-pdf")
    public Result<PdfParseResult> parsePdf(@RequestParam("file") MultipartFile file) {
        return Result.success(pdfParseService.parsePdf(file));
    }
}
