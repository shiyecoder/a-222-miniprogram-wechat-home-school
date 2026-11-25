package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 课程安排（课表）实体类
 */
@Data
@TableName("course_schedule")
public class CourseSchedule implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 课程ID */
    private Long courseId;
    
    /** 班级ID */
    private Long classId;
    
    /** 任课教师ID */
    private Long teacherId;
    
    /** 学期 */
    private String semester;
    
    /** 星期几：1-7 */
    private Integer weekDay;
    
    /** 开始节次 */
    private Integer startSection;
    
    /** 结束节次 */
    private Integer endSection;
    
    /** 教室 */
    private String classroom;
    
    /** 开始周 */
    private Integer startWeek;
    
    /** 结束周 */
    private Integer endWeek;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 课程名称（非数据库字段） */
    @TableField(exist = false)
    private String courseName;
    
    /** 班级名称（非数据库字段） */
    @TableField(exist = false)
    private String className;
    
    /** 教师姓名（非数据库字段） */
    @TableField(exist = false)
    private String teacherName;
}
