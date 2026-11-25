package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 学校表
 */
@Data
@TableName("org_school")
public class OrgSchool implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 学校名称 */
    private String schoolName;
    
    /** 学校代码 */
    private String schoolCode;
    
    /** 学校地址 */
    private String address;
    
    /** 学校Logo */
    private String logo;
    
    /** 学校简介 */
    private String description;
    
    /** 状态 */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}









