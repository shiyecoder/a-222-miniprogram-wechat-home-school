package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 考勤记录实体类
 */
@Data
@TableName("attendance")
public class Attendance implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 学生用户ID */
    private Long studentId;
    
    /** 课程ID */
    private Long courseId;
    
    /** 课程安排ID */
    private Long scheduleId;
    
    /** 考勤日期 */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate attendanceDate;
    
    /** 状态：1-出勤 2-迟到 3-早退 4-请假 5-旷课 */
    private Integer status;
    
    /** 备注 */
    private String remark;
    
    /** 记录人ID */
    private Long recorderId;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 学号（非数据库字段） */
    @TableField(exist = false)
    private String studentNo;
    
    /** 学生姓名（非数据库字段） */
    @TableField(exist = false)
    private String studentName;
    
    /** 班级名称（非数据库字段） */
    @TableField(exist = false)
    private String className;
    
    /** 课程名称（非数据库字段） */
    @TableField(exist = false)
    private String courseName;
    
    /** 记录人姓名（非数据库字段） */
    @TableField(exist = false)
    private String recorderName;
}
