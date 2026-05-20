package com.interviewflow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.interviewflow.common.BusinessException;
import com.interviewflow.config.UserContext;
import com.interviewflow.dto.ResumeCreateRequest;
import com.interviewflow.dto.ResumeUpdateRequest;
import com.interviewflow.dto.ResumeVO;
import com.interviewflow.entity.TbResume;
import com.interviewflow.mapper.TbResumeMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResumeService {

    private final TbResumeMapper resumeMapper;

    public ResumeService(TbResumeMapper resumeMapper) {
        this.resumeMapper = resumeMapper;
    }

    public ResumeVO create(ResumeCreateRequest request) {
        TbResume resume = new TbResume();
        resume.setUserId(UserContext.requireUserId());
        resume.setTitle(request.getTitle());
        resume.setContent(request.getContent());
        resumeMapper.insert(resume);
        return toVO(resume);
    }

    public List<ResumeVO> list() {
        List<TbResume> resumes = resumeMapper.selectList(
                new LambdaQueryWrapper<TbResume>()
                        .eq(TbResume::getUserId, UserContext.requireUserId())
                        .orderByDesc(TbResume::getUpdatedAt));
        return resumes.stream().map(this::toVO).collect(Collectors.toList());
    }

    public ResumeVO getById(Long id) {
        TbResume resume = resumeMapper.selectById(id);
        if (resume == null || !resume.getUserId().equals(UserContext.requireUserId())) {
            throw new BusinessException("简历不存在");
        }
        return toVO(resume);
    }

    public ResumeVO update(Long id, ResumeUpdateRequest request) {
        TbResume resume = resumeMapper.selectById(id);
        if (resume == null || !resume.getUserId().equals(UserContext.requireUserId())) {
            throw new BusinessException("简历不存在");
        }
        resume.setTitle(request.getTitle());
        resume.setContent(request.getContent());
        resumeMapper.updateById(resume);
        return toVO(resume);
    }

    public void delete(Long id) {
        TbResume resume = resumeMapper.selectById(id);
        if (resume == null || !resume.getUserId().equals(UserContext.requireUserId())) {
            throw new BusinessException("简历不存在");
        }
        resumeMapper.deleteById(id);
    }

    private ResumeVO toVO(TbResume resume) {
        ResumeVO vo = new ResumeVO();
        vo.setId(resume.getId());
        vo.setTitle(resume.getTitle());
        vo.setContent(resume.getContent());
        vo.setCreatedAt(resume.getCreatedAt());
        vo.setUpdatedAt(resume.getUpdatedAt());
        return vo;
    }
}
