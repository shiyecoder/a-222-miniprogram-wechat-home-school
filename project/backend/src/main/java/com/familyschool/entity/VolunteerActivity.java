package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 志愿活动实体类
 */
@Data
@TableName("volunteer_activity")
public class VolunteerActivity implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 社区ID */
    private Long communityId;
    
    /** 活动标题 */
    private String title;
    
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
    
    /** 状态：0-草稿 1-已发布 2-进行中 3-已结束 4-已取消 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
    
    /** 删除标志 */
    private Integer deleted;
    
    /** 社区名称（非数据库字段） */
    @TableField(exist = false)
    private String communityName;
}
