package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 专业表
 */
@Data
@TableName("org_major")
public class OrgMajor implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 所属学院ID */
    private Long collegeId;
    
    /** 专业名称 */
    private String majorName;
    
    /** 专业代码 */
    private String majorCode;
    
    /** 专业简介 */
    private String description;
    
    /** 状态 */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    /** 学院名称 */
    @TableField(exist = false)
    private String collegeName;
}









