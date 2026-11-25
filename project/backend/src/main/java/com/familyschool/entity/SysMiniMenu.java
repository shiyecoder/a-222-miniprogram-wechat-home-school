package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 小程序菜单表
 */
@Data
@TableName("sys_mini_menu")
public class SysMiniMenu implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 父菜单ID */
    private Long parentId;
    
    /** 菜单名称 */
    private String menuName;
    
    /** 菜单类型：1-Tab页 2-功能页 3-按钮 */
    private Integer menuType;
    
    /** 页面路径 */
    private String pagePath;
    
    /** 权限标识 */
    private String permission;
    
    /** 菜单图标 */
    private String icon;
    
    /** 排序 */
    private Integer sortOrder;
    
    /** 是否可见 */
    private Integer visible;
    
    /** 状态 */
    private Integer status;
    
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /** 删除标志 */
    @TableLogic
    private Integer deleted;
    
    /** 子菜单 */
    @TableField(exist = false)
    private List<SysMiniMenu> children;
}









