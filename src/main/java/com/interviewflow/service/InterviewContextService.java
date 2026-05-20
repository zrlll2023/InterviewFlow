package com.interviewflow.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.interviewflow.entity.TbInterviewMessage;
import com.interviewflow.mapper.TbInterviewMessageMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Slf4j
@Service
public class InterviewContextService {

    private final TbInterviewMessageMapper messageMapper;

    private static final ConcurrentHashMap<Long, CopyOnWriteArrayList<String>> CONTEXT_CACHE = new ConcurrentHashMap<>();

    public InterviewContextService(TbInterviewMessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    public void appendMessage(Long sessionId, String role, String content) {
        String key = buildKey(sessionId);
        Map<String, String> msg = Map.of("role", role, "content", content);
        CONTEXT_CACHE.computeIfAbsent(sessionId, k -> new CopyOnWriteArrayList<>())
                .add(JSON.toJSONString(msg));
    }

    public List<Map<String, String>> getContext(Long sessionId) {
        List<String> raw = CONTEXT_CACHE.get(sessionId);
        if (raw == null) {
            return List.of();
        }
        return raw.stream()
                .map(s -> JSON.parseObject(s, new TypeReference<Map<String, String>>() {}))
                .collect(Collectors.toList());
    }

    public void persistAndClear(Long sessionId) {
        List<Map<String, String>> context = getContext(sessionId);
        log.info("持久化面试上下文: sessionId={}, 消息数={}", sessionId, context.size());
        for (int i = 0; i < context.size(); i++) {
            Map<String, String> msg = context.get(i);
            TbInterviewMessage message = new TbInterviewMessage();
            message.setSessionId(sessionId);
            message.setRole(msg.get("role"));
            message.setContent(msg.get("content"));
            message.setSequence(i + 1);
            messageMapper.insert(message);
        }
        CONTEXT_CACHE.remove(sessionId);
        log.info("面试上下文持久化完成并清除内存缓存: sessionId={}", sessionId);
    }

    private String buildKey(Long sessionId) {
        return "interview:session:" + sessionId + ":context";
    }
}
