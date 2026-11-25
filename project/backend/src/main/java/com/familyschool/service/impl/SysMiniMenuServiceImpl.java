package com.familyschool.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.familyschool.entity.SysMiniMenu;
import com.familyschool.mapper.SysMiniMenuMapper;
import com.familyschool.service.SysMiniMenuService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 小程序菜单Service实现
 */
@Service
public class SysMiniMenuServiceImpl extends ServiceImpl<SysMiniMenuMapper, SysMiniMenu> implements SysMiniMenuService {
    
    @Override
    public List<SysMiniMenu> getMenuTreeByRoleIds(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<SysMiniMenu> menus = baseMapper.selectMenusByRoleIds(roleIds);
        return buildMenuTree(menus);
    }
    
    @Override
    public List<SysMiniMenu> getAllMenuTree() {
        List<SysMiniMenu> menus = baseMapper.selectAllMenus();
        return buildMenuTree(menus);
    }
    
    @Override
    public List<SysMiniMenu> getMenuList() {
        return baseMapper.selectAllMenus();
    }
    
    /**
     * 构建菜单树
     */
    private List<SysMiniMenu> buildMenuTree(List<SysMiniMenu> menus) {
        List<SysMiniMenu> rootMenus = menus.stream()
                .filter(m -> m.getParentId() == null || m.getParentId() == 0)
                .collect(Collectors.toList());
        
        for (SysMiniMenu rootMenu : rootMenus) {
            rootMenu.setChildren(getChildren(rootMenu.getId(), menus));
        }
        
        return rootMenus;
    }
    
    private List<SysMiniMenu> getChildren(Long parentId, List<SysMiniMenu> allMenus) {
        List<SysMiniMenu> children = allMenus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .collect(Collectors.toList());
        
        for (SysMiniMenu child : children) {
            child.setChildren(getChildren(child.getId(), allMenus));
        }
        
        return children;
    }
}









