package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;

/**
 * 角色小程序菜单关联表
 */
@Data
@TableName("sys_role_mini_menu")
public class SysRoleMiniMenu implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 角色ID */
    private Long roleId;
    
    /** 小程序菜单ID */
    private Long miniMenuId;
}









