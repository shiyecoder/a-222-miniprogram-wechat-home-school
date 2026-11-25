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
 * 课程实体类
 */
@Data
@TableName("course")
public class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 课程名称 */
    private String courseName;
    
    /** 课程代码 */
    private String courseCode;
    
    /** 课程类型：1-必修 2-选修 3-公共课 */
    private Integer courseType;
    
    /** 学分 */
    private BigDecimal credit;
    
    /** 学时 */
    private Integer hours;
    
    /** 开课学院ID */
    private Long collegeId;
    
    /** 课程描述 */
    private String description;
    
    /** 状态：0-禁用 1-正常 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
    
    /** 删除标志：0-未删除 1-已删除 */
    private Integer deleted;
    
    /** 学院名称（非数据库字段） */
    @TableField(exist = false)
    private String collegeName;
}
