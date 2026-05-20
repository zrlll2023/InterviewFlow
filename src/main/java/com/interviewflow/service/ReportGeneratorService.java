package com.interviewflow.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.interviewflow.config.AiConfigHolder;
import com.interviewflow.entity.TbInterviewMessage;
import com.interviewflow.entity.TbInterviewReport;
import com.interviewflow.entity.TbInterviewSession;
import com.interviewflow.mapper.TbInterviewMessageMapper;
import com.interviewflow.mapper.TbInterviewReportMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReportGeneratorService {

    private final TbInterviewReportMapper reportMapper;
    private final TbInterviewMessageMapper messageMapper;
    private final AiClientService aiClientService;
    private final PromptTemplateService promptTemplateService;

    public ReportGeneratorService(TbInterviewReportMapper reportMapper,
                                  TbInterviewMessageMapper messageMapper,
                                  AiClientService aiClientService,
                                  PromptTemplateService promptTemplateService) {
        this.reportMapper = reportMapper;
        this.messageMapper = messageMapper;
        this.aiClientService = aiClientService;
        this.promptTemplateService = promptTemplateService;
    }

    @Async
    public void generateAsync(TbInterviewSession session, String apiKey, String baseUrl, String model) {
        log.info("异步生成报告开始: sessionId={}, difficulty={}", session.getId(), session.getDifficulty());
        AiConfigHolder.set(apiKey, baseUrl, model);
        try {
            doGenerate(session);
        } finally {
            AiConfigHolder.clear();
        }
    }

    public void generateSync(TbInterviewSession session) {
        log.info("同步生成报告开始: sessionId={}", session.getId());
        doGenerate(session);
    }

    private void doGenerate(TbInterviewSession session) {
        try {
            List<Map<String, String>> context = reconstructContextFromDb(session.getId());
            log.info("报告生成: sessionId={}, 从DB恢复对话轮数={}", session.getId(), context.size());

            StringBuilder chatHistory = new StringBuilder();
            for (Map<String, String> msg : context) {
                String role = "interviewer".equals(msg.get("role")) ? "面试官" : "候选人";
                chatHistory.append(role).append(": ").append(msg.get("content")).append("\n\n");
            }

            String reportPrompt = promptTemplateService.buildReportPrompt(
                    session.getDifficulty(), chatHistory.toString());

            List<Map<String, String>> messages = List.of(
                    Map.of("role", "user", "content", reportPrompt));

            String aiResponse = aiClientService.chat(messages);

            String jsonStr = AiClientService.extractJsonFromAiResponse(aiResponse);
            JSONObject parsed = JSON.parseObject(jsonStr);

            TbInterviewReport report = new TbInterviewReport();
            report.setSessionId(session.getId());
            report.setScoreTotal(parsed.getInteger("score_total"));
            report.setScoreTechnical(parsed.getInteger("score_technical"));
            report.setScoreLogic(parsed.getInteger("score_logic"));
            report.setAdvantage(parsed.getString("advantage"));
            report.setDisadvantage(parsed.getString("disadvantage"));
            report.setDetailedFeedback(parsed.getString("detailed_feedback"));
            reportMapper.insert(report);

            log.info("报告生成成功: sessionId={}, 总分={}, 技术分={}, 逻辑分={}",
                    session.getId(), report.getScoreTotal(), report.getScoreTechnical(), report.getScoreLogic());
        } catch (Exception e) {
            log.error("报告生成失败: sessionId={}", session.getId(), e);
            TbInterviewReport report = new TbInterviewReport();
            report.setSessionId(session.getId());
            report.setScoreTotal(0);
            report.setScoreTechnical(0);
            report.setScoreLogic(0);
            report.setAdvantage("报告生成失败");
            report.setDisadvantage(e.getMessage());
            reportMapper.insert(report);
        }
    }

    private List<Map<String, String>> reconstructContextFromDb(Long sessionId) {
        List<TbInterviewMessage> dbMessages = messageMapper.selectList(
                new LambdaQueryWrapper<TbInterviewMessage>()
                        .eq(TbInterviewMessage::getSessionId, sessionId)
                        .orderByAsc(TbInterviewMessage::getSequence));
        return dbMessages.stream()
                .map(m -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("role", m.getRole());
                    map.put("content", m.getContent());
                    return map;
                })
                .collect(Collectors.toList());
    }
}
