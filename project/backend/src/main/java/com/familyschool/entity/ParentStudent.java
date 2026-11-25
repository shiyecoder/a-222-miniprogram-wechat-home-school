package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 家长-学生关联实体
 */
@Data
@TableName("stu_parent_bindind")
public class ParentStudent {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 家长用户ID
     */
    @TableField("parent_user_id")
    private Long parentId;
    
    /**
     * 学生用户ID
     */
    @TableField("student_user_id")
    private Long studentId;
    
    /**
     * 关系
     */
    private String relation;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
