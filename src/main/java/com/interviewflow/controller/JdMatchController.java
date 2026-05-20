package com.interviewflow.controller;

import com.alibaba.fastjson2.JSON;
import com.interviewflow.common.BusinessException;
import com.interviewflow.common.Result;
import com.interviewflow.dto.JdMatchHistoryVO;
import com.interviewflow.dto.JdMatchRequest;
import com.interviewflow.dto.JdMatchResult;
import com.interviewflow.dto.ResumeVO;
import com.interviewflow.service.AiClientService;
import com.interviewflow.service.JdMatchHistoryService;
import com.interviewflow.service.PromptTemplateService;
import com.interviewflow.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@Tag(name = "JD智能匹配")
@RestController
@RequestMapping("/api/jd")
public class JdMatchController {

    private final AiClientService aiClientService;
    private final PromptTemplateService promptTemplateService;
    private final ResumeService resumeService;
    private final JdMatchHistoryService jdMatchHistoryService;

    public JdMatchController(AiClientService aiClientService,
                             PromptTemplateService promptTemplateService,
                             ResumeService resumeService,
                             JdMatchHistoryService jdMatchHistoryService) {
        this.aiClientService = aiClientService;
        this.promptTemplateService = promptTemplateService;
        this.resumeService = resumeService;
        this.jdMatchHistoryService = jdMatchHistoryService;
    }

    @Operation(summary = "简历与JD匹配度分析")
    @PostMapping("/match")
    public Result<JdMatchResult> match(@Valid @RequestBody JdMatchRequest request) {
        ResumeVO resume = resumeService.getById(request.getResumeId());
        String prompt = promptTemplateService.buildJdMatchPrompt(resume.getContent(), request.getJdText());

        String aiResponse = aiClientService.chat(List.of(
                Map.of("role", "user", "content", prompt)
        ), 4096);

        String jsonStr = AiClientService.extractJsonFromAiResponse(aiResponse);

        try {
            JdMatchResult result = JSON.parseObject(jsonStr, JdMatchResult.class);
            
            // Save to history
            jdMatchHistoryService.saveMatch(
                    request.getResumeId(),
                    request.getJdText(),
                    request.getJdUrl(),
                    result.getMatchScore(),
                    result.getWeaknesses(),
                    result.getStrengths(),
                    result.getRecommendations()
            );
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("JD匹配解析失败: {}", jsonStr, e);
            throw new BusinessException("AI匹配结果解析失败: " + e.getMessage() + "。请尝试简化JD内容或重试。");
        }
    }
}
