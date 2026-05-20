package com.interviewflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("tb_experience")
public class TbExperience {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String company;
    private String position;
    private String tags;
    private String content;
    private LocalDateTime createdAt;
}
