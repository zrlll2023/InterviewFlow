package com.interviewflow.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.interviewflow.common.BusinessException;
import com.interviewflow.config.UserContext;
import com.interviewflow.dto.JdMatchHistoryDetailVO;
import com.interviewflow.dto.JdMatchHistoryVO;
import com.interviewflow.entity.TbJdMatchHistory;
import com.interviewflow.entity.TbResume;
import com.interviewflow.mapper.TbJdMatchHistoryMapper;
import com.interviewflow.mapper.TbResumeMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JdMatchHistoryService {

    private final TbJdMatchHistoryMapper jdMatchHistoryMapper;
    private final TbResumeMapper resumeMapper;

    public JdMatchHistoryService(TbJdMatchHistoryMapper jdMatchHistoryMapper, TbResumeMapper resumeMapper) {
        this.jdMatchHistoryMapper = jdMatchHistoryMapper;
        this.resumeMapper = resumeMapper;
    }

    public JdMatchHistoryVO saveMatch(Long resumeId, String jdText, String jdUrl, Integer matchScore,
                                      List<String> weaknesses, List<String> strengths, List<String> recommendations) {
        Long userId = UserContext.requireUserId();

        int count = jdMatchHistoryMapper.selectCount(
                new LambdaQueryWrapper<TbJdMatchHistory>()
                        .eq(TbJdMatchHistory::getUserId, userId)
        ).intValue();
        String title = String.format("JD 匹配 #%03d", count + 1);

        TbJdMatchHistory history = new TbJdMatchHistory();
        history.setUserId(userId);
        history.setTitle(title);
        history.setResumeId(resumeId);
        history.setJdText(jdText);
        history.setJdUrl(jdUrl);
        history.setMatchScore(matchScore);
        history.setWeaknesses(JSON.toJSONString(weaknesses));
        history.setStrengths(JSON.toJSONString(strengths));
        history.setRecommendations(JSON.toJSONString(recommendations));
        history.setCreatedAt(LocalDateTime.now());
        history.setUpdatedAt(LocalDateTime.now());
        jdMatchHistoryMapper.insert(history);

        return toVO(history);
    }

    public List<JdMatchHistoryVO> listByUser() {
        Long userId = UserContext.requireUserId();
        List<TbJdMatchHistory> list = jdMatchHistoryMapper.selectList(
                new LambdaQueryWrapper<TbJdMatchHistory>()
                        .eq(TbJdMatchHistory::getUserId, userId)
                        .orderByDesc(TbJdMatchHistory::getCreatedAt)
        );
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    public JdMatchHistoryDetailVO getDetail(Long id) {
        Long userId = UserContext.requireUserId();
        TbJdMatchHistory history = jdMatchHistoryMapper.selectById(id);
        if (history == null || !history.getUserId().equals(userId)) {
            throw new BusinessException("记录不存在");
        }
        return toDetailVO(history);
    }

    public void update(Long id, String title, String jdUrl) {
        Long userId = UserContext.requireUserId();
        TbJdMatchHistory history = jdMatchHistoryMapper.selectById(id);
        if (history == null || !history.getUserId().equals(userId)) {
            throw new BusinessException("记录不存在");
        }
        if (title != null) {
            history.setTitle(title);
        }
        if (jdUrl != null) {
            history.setJdUrl(jdUrl);
        }
        history.setUpdatedAt(LocalDateTime.now());
        jdMatchHistoryMapper.updateById(history);
    }

    public void delete(Long id) {
        Long userId = UserContext.requireUserId();
        TbJdMatchHistory history = jdMatchHistoryMapper.selectById(id);
        if (history == null || !history.getUserId().equals(userId)) {
            throw new BusinessException("记录不存在");
        }
        jdMatchHistoryMapper.deleteById(id);
    }

    private JdMatchHistoryVO toVO(TbJdMatchHistory history) {
        JdMatchHistoryVO vo = new JdMatchHistoryVO();
        vo.setId(history.getId());
        vo.setTitle(history.getTitle());
        vo.setMatchScore(history.getMatchScore());
        vo.setJdUrl(history.getJdUrl());
        vo.setCreatedAt(history.getCreatedAt());
        if (history.getResumeId() != null) {
            TbResume resume = resumeMapper.selectById(history.getResumeId());
            if (resume != null) {
                vo.setResumeTitle(resume.getTitle());
            }
        }
        return vo;
    }

    private JdMatchHistoryDetailVO toDetailVO(TbJdMatchHistory history) {
        JdMatchHistoryDetailVO vo = new JdMatchHistoryDetailVO();
        vo.setId(history.getId());
        vo.setTitle(history.getTitle());
        vo.setJdText(history.getJdText());
        vo.setJdUrl(history.getJdUrl());
        vo.setMatchScore(history.getMatchScore());
        vo.setCreatedAt(history.getCreatedAt());
        vo.setUpdatedAt(history.getUpdatedAt());
        if (history.getResumeId() != null) {
            TbResume resume = resumeMapper.selectById(history.getResumeId());
            if (resume != null) {
                vo.setResumeTitle(resume.getTitle());
            }
        }
        vo.setWeaknesses(parseJsonList(history.getWeaknesses()));
        vo.setStrengths(parseJsonList(history.getStrengths()));
        vo.setRecommendations(parseJsonList(history.getRecommendations()));
        return vo;
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return JSON.parseArray(json, String.class);
        } catch (Exception e) {
            return List.of();
        }
    }
}
