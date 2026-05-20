package com.interviewflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("tb_jd_match_history")
public class TbJdMatchHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private Long resumeId;
    private String jdText;
    private String jdUrl;
    private Integer matchScore;
    private String weaknesses;
    private String strengths;
    private String recommendations;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
