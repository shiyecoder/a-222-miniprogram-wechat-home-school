package com.familyschool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.familyschool.entity.SysMiniMenu;

import java.util.List;

/**
 * 小程序菜单Service接口
 */
public interface SysMiniMenuService extends IService<SysMiniMenu> {
    
    /**
     * 根据角色ID列表获取小程序菜单树
     */
    List<SysMiniMenu> getMenuTreeByRoleIds(List<Long> roleIds);
    
    /**
     * 获取所有小程序菜单树
     */
    List<SysMiniMenu> getAllMenuTree();
    
    /**
     * 获取小程序菜单列表
     */
    List<SysMiniMenu> getMenuList();
}









