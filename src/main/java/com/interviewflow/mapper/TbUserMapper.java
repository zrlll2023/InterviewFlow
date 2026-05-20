package com.interviewflow.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.interviewflow.entity.TbUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TbUserMapper extends BaseMapper<TbUser> {
}
