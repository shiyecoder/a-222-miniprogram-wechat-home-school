package com.familyschool.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.familyschool.entity.OrgClass;
import com.familyschool.entity.OrgCollege;
import com.familyschool.entity.SysUser;
import com.familyschool.entity.SysUserRole;
import com.familyschool.mapper.OrgClassMapper;
import com.familyschool.mapper.OrgCollegeMapper;
import com.familyschool.mapper.SysUserMapper;
import com.familyschool.mapper.SysUserRoleMapper;
import com.familyschool.service.SysUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户Service实现
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
    
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    
    @Autowired
    private OrgCollegeMapper collegeMapper;
    
    @Autowired
    private OrgClassMapper classMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public SysUser getByUsername(String username) {
        return baseMapper.selectByUsername(username);
    }
    
    @Override
    public SysUser getByPhone(String phone) {
        return baseMapper.selectByPhone(phone);
    }
    
    @Override
    public Page<SysUser> pageUsers(Page<SysUser> page, SysUser query) {
        return pageUsers(page, query, null);
    }
    
    @Override
    public Page<SysUser> pageUsers(Page<SysUser> page, SysUser query, String userTypes) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            wrapper.like(StringUtils.isNotBlank(query.getUsername()), SysUser::getUsername, query.getUsername());
            wrapper.like(StringUtils.isNotBlank(query.getRealName()), SysUser::getRealName, query.getRealName());
            wrapper.like(StringUtils.isNotBlank(query.getPhone()), SysUser::getPhone, query.getPhone());
            wrapper.eq(query.getUserType() != null, SysUser::getUserType, query.getUserType());
            wrapper.eq(query.getStatus() != null, SysUser::getStatus, query.getStatus());
            wrapper.eq(query.getSchoolId() != null, SysUser::getSchoolId, query.getSchoolId());
            wrapper.eq(query.getCollegeId() != null, SysUser::getCollegeId, query.getCollegeId());
        }
        // 支持多用户类型查询（如同时查询辅导员和任课教师）
        if (StringUtils.isNotBlank(userTypes)) {
            List<Integer> typeList = Arrays.stream(userTypes.split(","))
                    .map(String::trim)
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
            wrapper.in(SysUser::getUserType, typeList);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> result = page(page, wrapper);
        
        // 填充学院名称和班级名称
        fillUserExtraInfo(result.getRecords());
        
        return result;
    }
    
    /**
     * 填充用户额外信息（学院名称、班级名称）
     */
    private void fillUserExtraInfo(List<SysUser> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        // 收集所有学院ID和班级ID
        Set<Long> collegeIds = records.stream()
                .map(SysUser::getCollegeId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Set<Long> classIds = records.stream()
                .map(SysUser::getClassId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        // 批量查询学院和班级
        Map<Long, String> collegeMap = collegeIds.isEmpty() ? Collections.emptyMap() :
                collegeMapper.selectBatchIds(collegeIds).stream()
                        .collect(Collectors.toMap(OrgCollege::getId, OrgCollege::getCollegeName));
        Map<Long, String> classMap = classIds.isEmpty() ? Collections.emptyMap() :
                classMapper.selectBatchIds(classIds).stream()
                        .collect(Collectors.toMap(OrgClass::getId, OrgClass::getClassName));
        
        // 填充名称
        for (SysUser user : records) {
            if (user.getCollegeId() != null) {
                user.setCollegeName(collegeMap.get(user.getCollegeId()));
            }
            if (user.getClassId() != null) {
                user.setClassName(classMap.get(user.getClassId()));
            }
            // 清除密码
            user.setPassword(null);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createUser(SysUser user, List<Long> roleIds) {
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // 生成邀请码（学生专用）
        if (user.getUserType() == 1) {
            user.setInviteCode(RandomUtil.randomString(8).toUpperCase());
        }
        // 保存用户
        boolean result = save(user);
        // 保存用户角色关联
        if (result && roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(SysUser user, List<Long> roleIds) {
        // 不更新密码
        user.setPassword(null);
        // 更新用户
        boolean result = updateById(user);
        // 更新用户角色关联
        if (result && roleIds != null) {
            userRoleMapper.deleteByUserId(user.getId());
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUser(Long id) {
        userRoleMapper.deleteByUserId(id);
        return removeById(id);
    }
    
    @Override
    public boolean resetPassword(Long id, String newPassword) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        return updateById(user);
    }
    
    @Override
    public boolean changePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = getById(id);
        if (user == null) {
            return false;
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        return updateById(user);
    }
    
    @Override
    public List<Long> getUserRoleIds(Long userId) {
        return baseMapper.selectRoleIdsByUserId(userId);
    }
}









