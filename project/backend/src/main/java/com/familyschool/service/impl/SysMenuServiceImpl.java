package com.familyschool.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.familyschool.entity.SysMenu;
import com.familyschool.mapper.SysMenuMapper;
import com.familyschool.service.SysMenuService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Web菜单Service实现
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {
    
    @Override
    public List<SysMenu> getMenuTreeByRoleIds(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<SysMenu> menus = baseMapper.selectMenusByRoleIds(roleIds);
        return buildMenuTree(menus);
    }
    
    @Override
    public List<SysMenu> getAllMenuTree() {
        List<SysMenu> menus = baseMapper.selectAllMenus();
        return buildMenuTree(menus);
    }
    
    @Override
    public List<SysMenu> getMenuList() {
        return baseMapper.selectAllMenus();
    }
    
    /**
     * 构建菜单树
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        // 获取所有根菜单
        List<SysMenu> rootMenus = menus.stream()
                .filter(m -> m.getParentId() == null || m.getParentId() == 0)
                .collect(Collectors.toList());
        
        // 递归设置子菜单
        for (SysMenu rootMenu : rootMenus) {
            rootMenu.setChildren(getChildren(rootMenu.getId(), menus));
        }
        
        return rootMenus;
    }
    
    /**
     * 递归获取子菜单
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = allMenus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .collect(Collectors.toList());
        
        for (SysMenu child : children) {
            child.setChildren(getChildren(child.getId(), allMenus));
        }
        
        return children;
    }
}









