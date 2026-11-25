package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 学院表
 */
@Data
@TableName("org_college")
public class OrgCollege implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 所属学校ID */
    private Long schoolId;
    
    /** 学院名称 */
    private String collegeName;
    
    /** 学院代码 */
    private String collegeCode;
    
    /** 学院简介 */
    private String description;
    
    /** 状态 */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    /** 学校名称 */
    @TableField(exist = false)
    private String schoolName;
}









