package com.interviewflow.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.interviewflow.common.BusinessException;
import com.interviewflow.config.UserContext;
import com.interviewflow.dto.ReportSummaryVO;
import com.interviewflow.dto.ReportVO;
import com.interviewflow.entity.TbInterviewMessage;
import com.interviewflow.entity.TbInterviewReport;
import com.interviewflow.entity.TbInterviewSession;
import com.interviewflow.mapper.TbInterviewMessageMapper;
import com.interviewflow.mapper.TbInterviewReportMapper;
import com.interviewflow.mapper.TbInterviewSessionMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final TbInterviewReportMapper reportMapper;
    private final TbInterviewSessionMapper sessionMapper;
    private final TbInterviewMessageMapper messageMapper;

    public ReportService(TbInterviewReportMapper reportMapper,
                         TbInterviewSessionMapper sessionMapper,
                         TbInterviewMessageMapper messageMapper) {
        this.reportMapper = reportMapper;
        this.sessionMapper = sessionMapper;
        this.messageMapper = messageMapper;
    }

    public ReportVO getBySessionId(Long sessionId) {
        TbInterviewSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(UserContext.requireUserId())) {
            throw new BusinessException("面试会话不存在");
        }
        TbInterviewReport report = reportMapper.selectOne(
                new LambdaQueryWrapper<TbInterviewReport>().eq(TbInterviewReport::getSessionId, sessionId));
        if (report == null) {
            throw new BusinessException("报告尚未生成");
        }
        return toVO(report);
    }

    public List<ReportSummaryVO> listReports() {
        List<TbInterviewSession> sessions = sessionMapper.selectList(
                new LambdaQueryWrapper<TbInterviewSession>()
                        .eq(TbInterviewSession::getUserId, UserContext.requireUserId())
                        .eq(TbInterviewSession::getStatus, "COMPLETED")
                        .orderByDesc(TbInterviewSession::getCreatedAt));

        return sessions.stream().map(session -> {
            ReportSummaryVO vo = new ReportSummaryVO();
            vo.setSessionId(session.getId());
            vo.setTargetPosition(session.getTargetPosition());
            vo.setDifficulty(session.getDifficulty());
            vo.setCreatedAt(session.getCreatedAt());

            TbInterviewReport report = reportMapper.selectOne(
                    new LambdaQueryWrapper<TbInterviewReport>().eq(TbInterviewReport::getSessionId, session.getId()));
            if (report != null) {
                vo.setScoreTotal(report.getScoreTotal());
            }

            Long messageCount = messageMapper.selectCount(
                    new LambdaQueryWrapper<TbInterviewMessage>().eq(TbInterviewMessage::getSessionId, session.getId()));
            vo.setMessageCount(messageCount.intValue());

            return vo;
        }).collect(Collectors.toList());
    }

    public void deleteReport(Long sessionId) {
        TbInterviewSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(UserContext.requireUserId())) {
            throw new BusinessException("面试记录不存在");
        }
        reportMapper.delete(new LambdaQueryWrapper<TbInterviewReport>().eq(TbInterviewReport::getSessionId, sessionId));
        messageMapper.delete(new LambdaQueryWrapper<TbInterviewMessage>().eq(TbInterviewMessage::getSessionId, sessionId));
        sessionMapper.deleteById(sessionId);
    }

    private ReportVO toVO(TbInterviewReport report) {
        ReportVO vo = new ReportVO();
        vo.setId(report.getId());
        vo.setSessionId(report.getSessionId());
        vo.setScoreTotal(report.getScoreTotal());
        vo.setScoreTechnical(report.getScoreTechnical());
        vo.setScoreLogic(report.getScoreLogic());
        vo.setAdvantage(report.getAdvantage());
        vo.setDisadvantage(report.getDisadvantage());
        vo.setCreatedAt(report.getCreatedAt());

        if (report.getDetailedFeedback() != null) {
            try {
                List<ReportVO.FeedbackItem> items = JSON.parseArray(report.getDetailedFeedback(), ReportVO.FeedbackItem.class);
                vo.setDetailedFeedback(items);
            } catch (Exception e) {
                vo.setDetailedFeedback(List.of());
            }
        }
        return vo;
    }
}
