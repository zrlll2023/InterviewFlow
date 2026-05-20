package com.interviewflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("tb_interview_report")
public class TbInterviewReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sessionId;
    private Integer scoreTotal;
    private Integer scoreTechnical;
    private Integer scoreLogic;
    private String advantage;
    private String disadvantage;
    private String detailedFeedback;
    private LocalDateTime createdAt;
}
