package com.familyschool.service;

import com.familyschool.dto.LoginDTO;
import com.familyschool.dto.RegisterDTO;
import com.familyschool.vo.LoginVO;

/**
 * 认证Service接口
 */
public interface AuthService {
    
    /**
     * 登录
     */
    LoginVO login(LoginDTO loginDTO);
    
    /**
     * 小程序登录
     */
    LoginVO miniLogin(LoginDTO loginDTO);
    
    /**
     * 注册
     */
    boolean register(RegisterDTO registerDTO);
    
    /**
     * 发送验证码
     */
    boolean sendSmsCode(String phone);
    
    /**
     * 绑定手机号
     */
    boolean bindPhone(Long userId, String phone, String code);
}









