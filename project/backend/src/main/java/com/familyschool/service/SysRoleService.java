package com.familyschool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.familyschool.entity.SysRole;

import java.util.List;

/**
 * 角色Service接口
 */
public interface SysRoleService extends IService<SysRole> {
    
    /**
     * 根据用户ID查询角色列表
     */
    List<SysRole> getRolesByUserId(Long userId);
    
    /**
     * 分页查询角色
     */
    Page<SysRole> pageRoles(Page<SysRole> page, SysRole query);
    
    /**
     * 创建角色
     */
    boolean createRole(SysRole role, List<Long> menuIds, List<Long> miniMenuIds);
    
    /**
     * 更新角色
     */
    boolean updateRole(SysRole role, List<Long> menuIds, List<Long> miniMenuIds);
    
    /**
     * 删除角色
     */
    boolean deleteRole(Long id);
    
    /**
     * 获取角色的Web菜单ID列表
     */
    List<Long> getRoleMenuIds(Long roleId);
    
    /**
     * 获取角色的小程序菜单ID列表
     */
    List<Long> getRoleMiniMenuIds(Long roleId);
}









