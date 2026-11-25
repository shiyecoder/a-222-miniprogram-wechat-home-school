package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 等级考试实体类
 */
@Data
@TableName("level_exam")
public class LevelExam implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 考试名称 */
    private String examName;
    
    /** 考试类型 */
    private String examType;
    
    /** 考试日期 */
    private LocalDate examDate;
    
    /** 报名开始时间 */
    private LocalDateTime signupStart;
    
    /** 报名截止时间 */
    private LocalDateTime signupEnd;
    
    /** 报名费用 */
    private BigDecimal fee;
    
    /** 考试说明 */
    private String description;
    
    /** 状态：0-未开始 1-报名中 2-已结束 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
    
    /** 删除标志 */
    private Integer deleted;
}
