package com.familyschool.controller;

import com.familyschool.common.Result;
import com.familyschool.dto.LoginDTO;
import com.familyschool.dto.RegisterDTO;
import com.familyschool.entity.SysUser;
import com.familyschool.security.SecurityUtils;
import com.familyschool.service.AuthService;
import com.familyschool.service.SysUserService;
import com.familyschool.vo.LoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 认证Controller
 */
@Api(tags = "认证管理")
@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private SysUserService sysUserService;
    
    @ApiOperation("获取当前用户信息")
    @GetMapping("/info")
    public Result<SysUser> getUserInfo() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return Result.unauthorized();
        }
        SysUser user = sysUserService.getById(userId);
        if (user != null) {
            user.setPassword(null); // 不返回密码
        }
        return Result.success(user);
    }
    
    @ApiOperation("登出")
    @PostMapping("/logout")
    public Result<Boolean> logout() {
        // 如果使用token黑名单机制，可以在这里将token加入黑名单
        // 目前使用的是无状态JWT，前端清除token即可
        return Result.success(true);
    }
    
    @ApiOperation("Web登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO loginDTO) {
        try {
            LoginVO vo = authService.login(loginDTO);
            return Result.success(vo);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("小程序登录")
    @PostMapping("/mini/login")
    public Result<LoginVO> miniLogin(@Validated @RequestBody LoginDTO loginDTO) {
        try {
            LoginVO vo = authService.miniLogin(loginDTO);
            return Result.success(vo);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("注册")
    @PostMapping("/register")
    public Result<Boolean> register(@Validated @RequestBody RegisterDTO registerDTO) {
        try {
            boolean result = authService.register(registerDTO);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("发送验证码")
    @PostMapping("/sendSmsCode")
    public Result<Boolean> sendSmsCode(@RequestParam String phone) {
        try {
            boolean result = authService.sendSmsCode(phone);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("绑定手机号")
    @PostMapping("/bindPhone")
    public Result<Boolean> bindPhone(@RequestParam String phone, @RequestParam String code) {
        try {
            Long userId = SecurityUtils.getUserId();
            if (userId == null) {
                return Result.unauthorized();
            }
            boolean result = authService.bindPhone(userId, phone, code);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}


