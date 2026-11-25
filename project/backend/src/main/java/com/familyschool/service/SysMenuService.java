package com.familyschool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.familyschool.entity.SysMenu;

import java.util.List;

/**
 * Web菜单Service接口
 */
public interface SysMenuService extends IService<SysMenu> {
    
    /**
     * 根据角色ID列表获取菜单树
     */
    List<SysMenu> getMenuTreeByRoleIds(List<Long> roleIds);
    
    /**
     * 获取所有菜单树
     */
    List<SysMenu> getAllMenuTree();
    
    /**
     * 获取菜单列表
     */
    List<SysMenu> getMenuList();
}









