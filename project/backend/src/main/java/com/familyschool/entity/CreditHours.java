package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 二课学时记录表
 */
@Data
@TableName("credit_hours")
public class CreditHours implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 学生用户ID */
    private Long studentId;
    
    /** 来源类型：1-校级活动 2-院级活动 3-社区志愿活动 */
    private Integer sourceType;
    
    /** 来源ID */
    private Long sourceId;
    
    /** 来源名称 */
    private String sourceName;
    
    /** 学时数 */
    private BigDecimal creditHours;
    
    /** 发放时间 */
    private LocalDateTime grantTime;
    
    /** 操作人ID */
    private Long operatorId;
    
    /** 备注 */
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 学生姓名 */
    @TableField(exist = false)
    private String studentName;
    
    /** 操作人姓名 */
    @TableField(exist = false)
    private String operatorName;
}









