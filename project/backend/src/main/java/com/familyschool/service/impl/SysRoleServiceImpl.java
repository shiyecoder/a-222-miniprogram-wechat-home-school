package com.familyschool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.familyschool.entity.SysRole;
import com.familyschool.entity.SysRoleMenu;
import com.familyschool.entity.SysRoleMiniMenu;
import com.familyschool.mapper.SysMenuMapper;
import com.familyschool.mapper.SysMiniMenuMapper;
import com.familyschool.mapper.SysRoleMapper;
import com.familyschool.mapper.SysRoleMenuMapper;
import com.familyschool.mapper.SysRoleMiniMenuMapper;
import com.familyschool.service.SysRoleService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色Service实现
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {
    
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;
    
    @Autowired
    private SysRoleMiniMenuMapper roleMiniMenuMapper;
    
    @Autowired
    private SysMenuMapper menuMapper;
    
    @Autowired
    private SysMiniMenuMapper miniMenuMapper;
    
    @Override
    public List<SysRole> getRolesByUserId(Long userId) {
        return baseMapper.selectRolesByUserId(userId);
    }
    
    @Override
    public Page<SysRole> pageRoles(Page<SysRole> page, SysRole query) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StringUtils.isNotBlank(query.getRoleName()), SysRole::getRoleName, query.getRoleName());
            wrapper.like(StringUtils.isNotBlank(query.getRoleCode()), SysRole::getRoleCode, query.getRoleCode());
            wrapper.eq(query.getStatus() != null, SysRole::getStatus, query.getStatus());
        }
        wrapper.orderByAsc(SysRole::getId);
        return page(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createRole(SysRole role, List<Long> menuIds, List<Long> miniMenuIds) {
        boolean result = save(role);
        if (result) {
            // 保存Web菜单关联
            if (menuIds != null && !menuIds.isEmpty()) {
                for (Long menuId : menuIds) {
                    SysRoleMenu roleMenu = new SysRoleMenu();
                    roleMenu.setRoleId(role.getId());
                    roleMenu.setMenuId(menuId);
                    roleMenuMapper.insert(roleMenu);
                }
            }
            // 保存小程序菜单关联
            if (miniMenuIds != null && !miniMenuIds.isEmpty()) {
                for (Long miniMenuId : miniMenuIds) {
                    SysRoleMiniMenu roleMiniMenu = new SysRoleMiniMenu();
                    roleMiniMenu.setRoleId(role.getId());
                    roleMiniMenu.setMiniMenuId(miniMenuId);
                    roleMiniMenuMapper.insert(roleMiniMenu);
                }
            }
        }
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRole(SysRole role, List<Long> menuIds, List<Long> miniMenuIds) {
        boolean result = updateById(role);
        if (result) {
            // 更新Web菜单关联
            roleMenuMapper.deleteByRoleId(role.getId());
            if (menuIds != null && !menuIds.isEmpty()) {
                for (Long menuId : menuIds) {
                    SysRoleMenu roleMenu = new SysRoleMenu();
                    roleMenu.setRoleId(role.getId());
                    roleMenu.setMenuId(menuId);
                    roleMenuMapper.insert(roleMenu);
                }
            }
            // 更新小程序菜单关联
            roleMiniMenuMapper.deleteByRoleId(role.getId());
            if (miniMenuIds != null && !miniMenuIds.isEmpty()) {
                for (Long miniMenuId : miniMenuIds) {
                    SysRoleMiniMenu roleMiniMenu = new SysRoleMiniMenu();
                    roleMiniMenu.setRoleId(role.getId());
                    roleMiniMenu.setMiniMenuId(miniMenuId);
                    roleMiniMenuMapper.insert(roleMiniMenu);
                }
            }
        }
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRole(Long id) {
        roleMenuMapper.deleteByRoleId(id);
        roleMiniMenuMapper.deleteByRoleId(id);
        return removeById(id);
    }
    
    @Override
    public List<Long> getRoleMenuIds(Long roleId) {
        return menuMapper.selectMenuIdsByRoleId(roleId);
    }
    
    @Override
    public List<Long> getRoleMiniMenuIds(Long roleId) {
        return miniMenuMapper.selectMenuIdsByRoleId(roleId);
    }
}









