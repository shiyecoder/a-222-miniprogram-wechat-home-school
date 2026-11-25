package com.familyschool.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.SysUser;
import com.familyschool.security.SecurityUtils;
import com.familyschool.service.AuthService;
import com.familyschool.service.SysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户个人中心Controller
 */
@Api(tags = "用户个人中心")
@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private SysUserService sysUserService;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @ApiOperation("分页查询用户（小程序端）")
    @GetMapping("/page")
    public Result<PageResult<SysUser>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer userType,
            SysUser query) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return Result.unauthorized();
        }
        
        // 获取当前用户，判断角色
        SysUser currentUser = sysUserService.getById(userId);
        
        Page<SysUser> page = new Page<>(current, size);
        query = query != null ? query : new SysUser();
        
        if (userType != null) {
            query.setUserType(userType);
        }
        
        // 辅导员(5)或任课教师(6)：只能看到自己班级的用户
        if (currentUser != null && currentUser.getUserType() != null) {
            Integer currentUserType = currentUser.getUserType();
            if (currentUserType == 5 || currentUserType == 6) {
                // 只能查看自己班级的学生
                if (currentUser.getClassId() != null) {
                    query.setClassId(currentUser.getClassId());
                }
            }
            // 家长(2)不应该能查询用户列表，这里可以返回空
            if (currentUserType == 2) {
                return Result.success(new PageResult<>(0L, 0L, current, size, java.util.Collections.emptyList()));
            }
        }
        
        Page<SysUser> result = sysUserService.pageUsers(page, query, null);
        // 隐藏密码
        result.getRecords().forEach(u -> u.setPassword(null));
        PageResult<SysUser> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }

    @ApiOperation("更新个人资料")
    @PutMapping("/profile")
    public Result<Boolean> updateProfile(@RequestBody SysUser user) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return Result.unauthorized();
        }
        
        // 只允许更新部分字段
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setRealName(user.getRealName());
        updateUser.setGender(user.getGender());
        updateUser.setEmail(user.getEmail());
        updateUser.setAvatar(user.getAvatar());
        
        // 如果要更新手机号，需要验证码
        // 这里简化处理，直接更新
        if (user.getPhone() != null) {
            updateUser.setPhone(user.getPhone());
        }
        
        boolean result = sysUserService.updateById(updateUser);
        return Result.success(result);
    }
    
    @ApiOperation("修改密码")
    @PutMapping("/password")
    public Result<Boolean> changePassword(@RequestBody Map<String, String> params) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return Result.unauthorized();
        }
        
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        
        if (oldPassword == null || newPassword == null) {
            return Result.error("参数不完整");
        }
        
        SysUser user = sysUserService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 验证原密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }
        
        // 更新密码
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setPassword(passwordEncoder.encode(newPassword));
        
        boolean result = sysUserService.updateById(updateUser);
        return Result.success(result);
    }
    
    @ApiOperation("发送短信验证码")
    @PostMapping("/send-sms")
    public Result<Boolean> sendSms(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        if (phone == null || phone.length() != 11) {
            return Result.error("手机号格式不正确");
        }
        
        try {
            boolean result = authService.sendSmsCode(phone);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}








