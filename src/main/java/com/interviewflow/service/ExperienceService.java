package com.interviewflow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.interviewflow.common.BusinessException;
import com.interviewflow.config.UserContext;
import com.interviewflow.dto.ExperienceCreateRequest;
import com.interviewflow.dto.ExperienceUpdateRequest;
import com.interviewflow.dto.ExperienceVO;
import com.interviewflow.entity.TbExperience;
import com.interviewflow.mapper.TbExperienceMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExperienceService {

    private final TbExperienceMapper experienceMapper;

    public ExperienceService(TbExperienceMapper experienceMapper) {
        this.experienceMapper = experienceMapper;
    }

    public ExperienceVO create(ExperienceCreateRequest request) {
        TbExperience experience = new TbExperience();
        experience.setUserId(UserContext.requireUserId());
        experience.setCompany(request.getCompany());
        experience.setPosition(request.getPosition());
        experience.setTags(request.getTags());
        experience.setContent(request.getContent());
        experienceMapper.insert(experience);
        return toVO(experience);
    }

    public List<ExperienceVO> list() {
        List<TbExperience> experiences = experienceMapper.selectList(
                new LambdaQueryWrapper<TbExperience>()
                        .eq(TbExperience::getUserId, UserContext.requireUserId())
                        .orderByDesc(TbExperience::getCreatedAt));
        return experiences.stream().map(this::toVO).collect(Collectors.toList());
    }

    public ExperienceVO update(Long id, ExperienceUpdateRequest request) {
        TbExperience experience = experienceMapper.selectById(id);
        if (experience == null || !experience.getUserId().equals(UserContext.requireUserId())) {
            throw new BusinessException("面经不存在");
        }
        experience.setCompany(request.getCompany());
        experience.setPosition(request.getPosition());
        experience.setTags(request.getTags());
        experience.setContent(request.getContent());
        experienceMapper.updateById(experience);
        return toVO(experience);
    }

    public void delete(Long id) {
        TbExperience experience = experienceMapper.selectById(id);
        if (experience == null || !experience.getUserId().equals(UserContext.requireUserId())) {
            throw new BusinessException("面经不存在");
        }
        experienceMapper.deleteById(id);
    }

    public List<TbExperience> listByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return experienceMapper.selectBatchIds(ids);
    }

    private ExperienceVO toVO(TbExperience experience) {
        ExperienceVO vo = new ExperienceVO();
        vo.setId(experience.getId());
        vo.setCompany(experience.getCompany());
        vo.setPosition(experience.getPosition());
        vo.setTags(experience.getTags());
        vo.setContent(experience.getContent());
        vo.setCreatedAt(experience.getCreatedAt());
        return vo;
    }
}
