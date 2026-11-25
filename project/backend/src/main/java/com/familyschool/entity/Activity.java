package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 活动表（校级、院级活动）
 */
@Data
@TableName("activity")
public class Activity implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 活动标题 */
    private String title;
    
    /** 活动类型：1-校级活动 2-院级活动 */
    private Integer activityType;
    
    /** 封面图片 */
    private String coverImage;
    
    /** 活动内容 */
    private String content;
    
    /** 活动地点 */
    private String location;
    
    /** 开始时间 */
    private LocalDateTime startTime;
    
    /** 结束时间 */
    private LocalDateTime endTime;
    
    /** 报名开始时间 */
    private LocalDateTime signupStart;
    
    /** 报名截止时间 */
    private LocalDateTime signupEnd;
    
    /** 最大参与人数 */
    private Integer maxParticipants;
    
    /** 当前报名人数 */
    private Integer currentParticipants;
    
    /** 二课学时 */
    private BigDecimal creditHours;
    
    /** 学校ID */
    private Long schoolId;
    
    /** 学院ID */
    private Long collegeId;
    
    /** 发布人ID */
    private Long publisherId;
    
    /** 签到码（用于生成二维码扫码签到） */
    private String signCode;
    
    /** 状态：0-草稿 1-已发布 2-进行中 3-已结束 4-已取消 */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    /** 发布人姓名 */
    @TableField(exist = false)
    private String publisherName;
    
    /** 学校名称 */
    @TableField(exist = false)
    private String schoolName;
    
    /** 学院名称 */
    @TableField(exist = false)
    private String collegeName;
}









