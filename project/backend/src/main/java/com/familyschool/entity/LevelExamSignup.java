package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 等级考试报名实体类
 */
@Data
@TableName("level_exam_signup")
public class LevelExamSignup implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 考试ID */
    private Long examId;
    
    /** 学生用户ID */
    private Long studentId;
    
    /** 报名时间 */
    private LocalDateTime signupTime;
    
    /** 支付状态：0-未支付 1-已支付 */
    private Integer payStatus;
    
    /** 状态：1-已报名 2-已取消 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 考试名称（非数据库字段） */
    @TableField(exist = false)
    private String examName;
    
    /** 学号（非数据库字段） */
    @TableField(exist = false)
    private String studentNo;
    
    /** 学生姓名（非数据库字段） */
    @TableField(exist = false)
    private String studentName;
    
    /** 学院名称（非数据库字段） */
    @TableField(exist = false)
    private String collegeName;
    
    /** 班级名称（非数据库字段） */
    @TableField(exist = false)
    private String className;
}
