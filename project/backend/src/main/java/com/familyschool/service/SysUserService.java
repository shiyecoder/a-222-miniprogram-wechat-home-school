package com.familyschool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.familyschool.entity.SysUser;

import java.util.List;

/**
 * 用户Service接口
 */
public interface SysUserService extends IService<SysUser> {
    
    /**
     * 根据用户名查询用户
     */
    SysUser getByUsername(String username);
    
    /**
     * 根据手机号查询用户
     */
    SysUser getByPhone(String phone);
    
    /**
     * 分页查询用户
     */
    Page<SysUser> pageUsers(Page<SysUser> page, SysUser query);
    
    /**
     * 分页查询用户（支持多用户类型）
     */
    Page<SysUser> pageUsers(Page<SysUser> page, SysUser query, String userTypes);
    
    /**
     * 创建用户
     */
    boolean createUser(SysUser user, List<Long> roleIds);
    
    /**
     * 更新用户
     */
    boolean updateUser(SysUser user, List<Long> roleIds);
    
    /**
     * 删除用户
     */
    boolean deleteUser(Long id);
    
    /**
     * 重置密码
     */
    boolean resetPassword(Long id, String newPassword);
    
    /**
     * 修改密码
     */
    boolean changePassword(Long id, String oldPassword, String newPassword);
    
    /**
     * 获取用户角色ID列表
     */
    List<Long> getUserRoleIds(Long userId);
}









