package com.interviewflow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.interviewflow.common.BusinessException;
import com.interviewflow.config.AiConfigHolder;
import com.interviewflow.config.UserContext;
import com.interviewflow.dto.*;
import com.interviewflow.entity.TbExperience;
import com.interviewflow.entity.TbInterviewSession;
import com.interviewflow.entity.TbResume;
import com.interviewflow.mapper.TbInterviewSessionMapper;
import com.interviewflow.mapper.TbResumeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class InterviewService {

    private final TbInterviewSessionMapper sessionMapper;
    private final TbResumeMapper resumeMapper;
    private final ExperienceService experienceService;
    private final InterviewContextService contextService;
    private final AiClientService aiClientService;
    private final PromptTemplateService promptTemplateService;
    private final ReportGeneratorService reportGeneratorService;

    @Value("${ai.max-chat-rounds:8}")
    private int maxChatRounds;

    public InterviewService(TbInterviewSessionMapper sessionMapper,
                            TbResumeMapper resumeMapper,
                            ExperienceService experienceService,
                            InterviewContextService contextService,
                            AiClientService aiClientService,
                            PromptTemplateService promptTemplateService,
                            ReportGeneratorService reportGeneratorService) {
        this.sessionMapper = sessionMapper;
        this.resumeMapper = resumeMapper;
        this.experienceService = experienceService;
        this.contextService = contextService;
        this.aiClientService = aiClientService;
        this.promptTemplateService = promptTemplateService;
        this.reportGeneratorService = reportGeneratorService;
    }

    public InterviewStartResponse start(InterviewStartRequest request) {
        TbResume resume = resumeMapper.selectById(request.getResumeId());
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }

        TbInterviewSession session = new TbInterviewSession();
        session.setUserId(UserContext.requireUserId());
        session.setResumeId(request.getResumeId());
        session.setTargetPosition(request.getTargetPosition() != null ? request.getTargetPosition() : "");
        session.setJdText(request.getJdText() != null ? request.getJdText() : "");
        session.setDifficulty(request.getDifficulty() != null ? request.getDifficulty() : "MEDIUM");
        session.setStatus("ONGOING");
        sessionMapper.insert(session);

        log.info("面试会话创建: sessionId={}, userId={}, difficulty={}, position={}",
                session.getId(), session.getUserId(), session.getDifficulty(), session.getTargetPosition());

        String experienceContent = buildExperienceContent(request.getExperienceIds());
        String systemPrompt = promptTemplateService.buildInterviewSystemPrompt(
                session.getDifficulty(), session.getTargetPosition(),
                resume.getContent(), session.getJdText(), experienceContent);

        contextService.appendMessage(session.getId(), "system", systemPrompt);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", "请开始面试，提出第一个问题。"));

        String firstQuestion = aiClientService.chat(messages);
        contextService.appendMessage(session.getId(), "interviewer", firstQuestion);

        log.info("面试首题生成成功: sessionId={}, 首题长度={}", session.getId(), firstQuestion.length());

        InterviewStartResponse response = new InterviewStartResponse();
        response.setSessionId(session.getId());
        response.setFirstQuestion(firstQuestion);
        return response;
    }

    public ChatResponse chat(ChatRequest request) {
        TbInterviewSession session = sessionMapper.selectById(request.getSessionId());
        if (session == null || !session.getUserId().equals(UserContext.requireUserId())) {
            throw new BusinessException("面试会话不存在");
        }
        if ("COMPLETED".equals(session.getStatus())) {
            throw new BusinessException("面试已结束");
        }

        contextService.appendMessage(session.getId(), "candidate", request.getCandidateAnswer());

        List<Map<String, String>> context = contextService.getContext(session.getId());
        List<Map<String, String>> messages = new ArrayList<>();

        for (Map<String, String> msg : context) {
            String role = msg.get("role");
            String content = msg.get("content");
            String apiRole = switch (role) {
                case "system" -> "system";
                case "interviewer" -> "assistant";
                case "candidate" -> "user";
                default -> "user";
            };
            messages.add(Map.of("role", apiRole, "content", content));
        }

        long questionCount = context.stream()
                .filter(m -> "interviewer".equals(m.get("role")))
                .count();

        boolean isFinished = questionCount >= maxChatRounds;
        log.info("面试对话: sessionId={}, 当前提问轮次={}, 最大轮次={}, 是否结束={}",
                session.getId(), questionCount, maxChatRounds, isFinished);

        String userMessage = isFinished
                ? "候选人回答完毕，请给出你的最终评价和总结。"
                : "候选人已回答，请继续追问或提出下一个问题。";
        messages.add(Map.of("role", "user", "content", userMessage));

        String aiResponse = aiClientService.chat(messages);
        contextService.appendMessage(session.getId(), "interviewer", aiResponse);

        ChatResponse response = new ChatResponse();
        response.setSessionId(session.getId());
        response.setNextQuestion(aiResponse);
        response.setIsFinished(isFinished);

        if (isFinished) {
            finishInternal(session);
        }

        return response;
    }

    public SseEmitter chatStream(ChatRequest request) {
        TbInterviewSession session = sessionMapper.selectById(request.getSessionId());
        if (session == null || !session.getUserId().equals(UserContext.requireUserId())) {
            throw new BusinessException("面试会话不存在");
        }
        if ("COMPLETED".equals(session.getStatus())) {
            throw new BusinessException("面试已结束");
        }

        contextService.appendMessage(session.getId(), "candidate", request.getCandidateAnswer());

        List<Map<String, String>> context = contextService.getContext(session.getId());
        List<Map<String, String>> messages = new ArrayList<>();

        for (Map<String, String> msg : context) {
            String role = msg.get("role");
            String content = msg.get("content");
            String apiRole = switch (role) {
                case "system" -> "system";
                case "interviewer" -> "assistant";
                case "candidate" -> "user";
                default -> "user";
            };
            messages.add(Map.of("role", apiRole, "content", content));
        }

        long questionCount = context.stream()
                .filter(m -> "interviewer".equals(m.get("role")))
                .count();

        boolean isFinished = questionCount >= maxChatRounds;
        log.info("面试流式对话: sessionId={}, 当前提问轮次={}, 是否结束={}", session.getId(), questionCount, isFinished);

        String userMessage = isFinished
                ? "候选人回答完毕，请给出你的最终评价和总结。"
                : "候选人已回答，请继续追问或提出下一个问题。";
        messages.add(Map.of("role", "user", "content", userMessage));

        SseEmitter emitter = new SseEmitter(120_000L);

        final boolean finalIsFinished = isFinished;
        final Long sessionId = session.getId();
        final String apiKey = AiConfigHolder.getApiKey();
        final String baseUrl = AiConfigHolder.getBaseUrl();
        final String model = AiConfigHolder.getModel();

        aiClientService.chatStream(messages, emitter, fullContent -> {
            contextService.appendMessage(sessionId, "interviewer", fullContent);
            if (finalIsFinished) {
                finishInternalWithAiConfig(session, apiKey, baseUrl, model);
            }
        });

        return emitter;
    }

    public FinishResponse finish(InterviewFinishRequest request) {
        TbInterviewSession session = sessionMapper.selectById(request.getSessionId());
        if (session == null || !session.getUserId().equals(UserContext.requireUserId())) {
            throw new BusinessException("面试会话不存在");
        }
        log.info("用户主动结束面试: sessionId={}", session.getId());
        finishInternal(session);
        FinishResponse response = new FinishResponse();
        response.setSessionId(session.getId());
        response.setStatus(session.getStatus());
        return response;
    }

    private void finishInternal(TbInterviewSession session) {
        session.setStatus("COMPLETED");
        sessionMapper.updateById(session);
        contextService.persistAndClear(session.getId());
        log.info("面试会话结束: sessionId={}, 上下文已持久化到MySQL", session.getId());
        reportGeneratorService.generateAsync(session,
                AiConfigHolder.getApiKey(), AiConfigHolder.getBaseUrl(), AiConfigHolder.getModel());
    }

    private void finishInternalWithAiConfig(TbInterviewSession session, String apiKey, String baseUrl, String model) {
        session.setStatus("COMPLETED");
        sessionMapper.updateById(session);
        contextService.persistAndClear(session.getId());
        log.info("面试会话结束(SSE回调): sessionId={}, 上下文已持久化到MySQL", session.getId());
        reportGeneratorService.generateAsync(session, apiKey, baseUrl, model);
    }

    private String buildExperienceContent(List<Long> experienceIds) {
        if (experienceIds == null || experienceIds.isEmpty()) {
            return null;
        }
        List<TbExperience> experiences = experienceService.listByIds(experienceIds);
        return experiences.stream()
                .map(e -> "【" + e.getCompany() + " - " + e.getPosition() + "】\n" + e.getContent())
                .collect(Collectors.joining("\n\n"));
    }
}
