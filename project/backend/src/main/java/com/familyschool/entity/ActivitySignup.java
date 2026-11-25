package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 活动报名实体
 */
@Data
@TableName("activity_signup")
public class ActivitySignup {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 活动ID
     */
    private Long activityId;
    
    /**
     * 学生用户ID
     */
    private Long studentId;
    
    /**
     * 报名时间
     */
    private LocalDateTime signupTime;
    
    /**
     * 签到时间
     */
    private LocalDateTime checkInTime;
    
    /**
     * 签到状态：0-未签到 1-已签到
     */
    private Integer checkInStatus;
    
    /**
     * 学时是否已发放：0-否 1-是
     */
    private Integer creditGranted;
    
    /**
     * 状态：1-已报名 2-已取消
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    // ========== 非数据库字段，用于关联查询 ==========
    
    /**
     * 活动名称
     */
    @TableField(exist = false)
    private String activityName;
    
    /**
     * 活动封面
     */
    @TableField(exist = false)
    private String coverImage;
    
    /**
     * 活动地点
     */
    @TableField(exist = false)
    private String location;
    
    /**
     * 活动时间
     */
    @TableField(exist = false)
    private LocalDateTime activityTime;
    
    /**
     * 活动学时
     */
    @TableField(exist = false)
    private BigDecimal activityCreditHours;
    
    /**
     * 活动类型
     */
    @TableField(exist = false)
    private Integer activityType;
}
