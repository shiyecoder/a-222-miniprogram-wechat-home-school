package com.familyschool.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.familyschool.dto.LoginDTO;
import com.familyschool.dto.RegisterDTO;
import com.familyschool.entity.*;
import com.familyschool.mapper.ParentStudentMapper;
import com.familyschool.mapper.SysUserMapper;
import com.familyschool.mapper.SysUserRoleMapper;
import com.familyschool.service.AuthService;
import com.familyschool.service.SysMenuService;
import com.familyschool.service.SysMiniMenuService;
import com.familyschool.service.SysUserService;
import com.familyschool.utils.JwtUtils;
import com.familyschool.utils.SmsUtils;
import com.familyschool.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证Service实现
 */
@Service
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private SysUserService userService;
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    
    @Autowired
    private SysMenuService menuService;
    
    @Autowired
    private SysMiniMenuService miniMenuService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private ParentStudentMapper parentStudentMapper;
    
    @Autowired
    private SmsUtils smsUtils;
    
    private static final Map<String, String> SMS_CODE_CACHE = new HashMap<>();
    
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 查询用户
        SysUser user = userService.getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证状态
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }
        
        // 获取用户角色
        List<Long> roleIds = userMapper.selectRoleIdsByUserId(user.getId());
        
        // 生成Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getUserType());
        
        // 获取菜单
        List<SysMenu> menus = menuService.getMenuTreeByRoleIds(roleIds);
        
        // 获取权限列表
        List<String> permissions = new ArrayList<>();
        if (menus != null) {
            permissions = extractPermissions(menus);
        }
        
        // 构建返回结果
        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setAvatar(user.getAvatar());
        vo.setUserType(user.getUserType());
        vo.setSchoolId(user.getSchoolId());
        vo.setCollegeId(user.getCollegeId());
        vo.setClassId(user.getClassId());
        vo.setToken(token);
        vo.setMenus(menus);
        vo.setPermissions(permissions);
        
        return vo;
    }
    
    @Override
    public LoginVO miniLogin(LoginDTO loginDTO) {
        // 查询用户
        SysUser user = userService.getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证状态
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }
        
        // 获取用户角色
        List<Long> roleIds = userMapper.selectRoleIdsByUserId(user.getId());
        
        // 生成Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getUserType());
        
        // 获取小程序菜单
        List<SysMiniMenu> miniMenus = miniMenuService.getMenuTreeByRoleIds(roleIds);
        
        // 构建返回结果
        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setAvatar(user.getAvatar());
        vo.setUserType(user.getUserType());
        vo.setSchoolId(user.getSchoolId());
        vo.setCollegeId(user.getCollegeId());
        vo.setClassId(user.getClassId());
        vo.setToken(token);
        vo.setMiniMenus(miniMenus);
        
        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean register(RegisterDTO registerDTO) {
        SysUser existUser = userService.getByUsername(registerDTO.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 家长注册需要验证邀请码
        SysUser boundStudent = null;
        if (registerDTO.getUserType() == 2) {
            String inviteCode = registerDTO.getInviteCode();
            if (inviteCode == null || inviteCode.trim().isEmpty()) {
                throw new RuntimeException("家长注册需要输入学生邀请码");
            }
            LambdaQueryWrapper<SysUser> studentWrapper = new LambdaQueryWrapper<>();
            studentWrapper.eq(SysUser::getInviteCode, inviteCode.trim());
            studentWrapper.eq(SysUser::getUserType, 1);
            studentWrapper.eq(SysUser::getDeleted, 0);
            boundStudent = userMapper.selectOne(studentWrapper);
            if (boundStudent == null) {
                throw new RuntimeException("邀请码无效，请确认学生邀请码是否正确");
            }
        }
        
        SysUser user = new SysUser();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setUserType(registerDTO.getUserType());
        user.setSchoolId(registerDTO.getSchoolId());
        user.setCollegeId(registerDTO.getCollegeId());
        user.setClassId(registerDTO.getClassId());
        user.setPhone(registerDTO.getPhone());
        user.setStatus(1);
        
        if (registerDTO.getUserType() == 1) {
            user.setInviteCode(RandomUtil.randomString(8).toUpperCase());
        }
        
        boolean result = userService.save(user);
        
        if (result) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(Long.valueOf(registerDTO.getUserType() + 1));
            userRoleMapper.insert(userRole);
            
            // 家长注册成功后自动绑定学生
            if (registerDTO.getUserType() == 2 && boundStudent != null) {
                ParentStudent ps = new ParentStudent();
                ps.setParentId(user.getId());
                ps.setStudentId(boundStudent.getId());
                ps.setRelation("家长");
                ps.setCreateTime(java.time.LocalDateTime.now());
                parentStudentMapper.insert(ps);
                
                // 同步家长的学校/学院信息
                user.setSchoolId(boundStudent.getSchoolId());
                user.setCollegeId(boundStudent.getCollegeId());
                userService.updateById(user);
            }
        }
        
        return result;
    }
    
    @Override
    public boolean sendSmsCode(String phone) {
        String code = smsUtils.generateCode();
        smsUtils.sendCode(phone, code);
        // 存储验证码（5分钟有效）
        SMS_CODE_CACHE.put(phone, code);
        return true;
    }
    
    @Override
    public boolean bindPhone(Long userId, String phone, String code) {
        // 验证验证码
        String cachedCode = SMS_CODE_CACHE.get(phone);
        if (cachedCode == null || !cachedCode.equals(code)) {
            throw new RuntimeException("验证码错误或已过期");
        }
        
        // 更新手机号
        SysUser user = new SysUser();
        user.setId(userId);
        user.setPhone(phone);
        boolean result = userService.updateById(user);
        
        // 删除验证码
        if (result) {
            SMS_CODE_CACHE.remove(phone);
        }
        
        return result;
    }
    
    /**
     * 提取权限标识
     */
    private List<String> extractPermissions(List<SysMenu> menus) {
        List<String> permissions = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getPermission() != null && !menu.getPermission().isEmpty()) {
                permissions.add(menu.getPermission());
            }
            if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                permissions.addAll(extractPermissions(menu.getChildren()));
            }
        }
        return permissions;
    }
}

