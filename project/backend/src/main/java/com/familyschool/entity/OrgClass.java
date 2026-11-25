package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 班级表
 */
@Data
@TableName("org_class")
public class OrgClass implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 所属专业ID */
    private Long majorId;
    
    /** 所属学院ID */
    private Long collegeId;
    
    /** 班级名称 */
    private String className;
    
    /** 年级 */
    private String grade;
    
    /** 辅导员ID */
    private Long counselorId;
    
    /** 状态 */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    /** 专业名称 */
    @TableField(exist = false)
    private String majorName;
    
    /** 学院名称 */
    @TableField(exist = false)
    private String collegeName;
    
    /** 辅导员姓名 */
    @TableField(exist = false)
    private String counselorName;
}









