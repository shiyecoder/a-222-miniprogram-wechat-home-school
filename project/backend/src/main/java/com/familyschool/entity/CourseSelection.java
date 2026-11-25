package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 学生选课实体类
 */
@Data
@TableName("course_selection")
public class CourseSelection implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 学生用户ID */
    private Long studentId;

    /** 课程ID */
    private Long courseId;

    /** 学期 */
    private String semester;

    /** 状态：1-已选 2-已退 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String courseName;

    @TableField(exist = false)
    private String studentName;
}
