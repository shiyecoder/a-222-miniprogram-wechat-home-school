package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 校历实体类
 */
@Data
@TableName("school_calendar")
public class SchoolCalendar implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 学校ID */
    private Long schoolId;
    
    /** 学期 */
    private String semester;
    
    /** 事件名称 */
    private String eventName;
    
    /** 事件日期 */
    private LocalDate eventDate;
    
    /** 结束日期 */
    private LocalDate endDate;
    
    /** 事件类型：1-假期 2-考试 3-活动 4-其他 */
    private Integer eventType;
    
    /** 描述 */
    private String description;
    
    /** 创建时间 */
    private LocalDateTime createTime;
}
