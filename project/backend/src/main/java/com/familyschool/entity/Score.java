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
 * 成绩实体类
 */
@Data
@TableName("score")
public class Score implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 学生用户ID */
    private Long studentId;
    
    /** 课程ID */
    private Long courseId;
    
    /** 学期 */
    private String semester;
    
    /** 平时成绩 */
    private BigDecimal regularScore;
    
    /** 期中成绩 */
    private BigDecimal midtermScore;
    
    /** 期末成绩 */
    private BigDecimal finalScore;
    
    /** 总成绩 */
    private BigDecimal totalScore;
    
    /** 绩点 */
    private BigDecimal gpa;
    
    /** 录入教师ID */
    private Long teacherId;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
    
    /** 学号（非数据库字段） */
    @TableField(exist = false)
    private String studentNo;
    
    /** 学生姓名（非数据库字段） */
    @TableField(exist = false)
    private String studentName;
    
    /** 课程名称（非数据库字段） */
    @TableField(exist = false)
    private String courseName;
}
