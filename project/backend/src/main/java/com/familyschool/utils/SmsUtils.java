package com.familyschool.utils;

import cn.hutool.core.util.RandomUtil;
import org.springframework.stereotype.Component;

/**
 * 短信验证码工具类
 * 验证码直接输出到控制台
 */
@Component
public class SmsUtils {
    
    /**
     * 生成6位随机验证码
     */
    public String generateCode() {
        return RandomUtil.randomNumbers(6);
    }
    
    /**
     * 发送验证码（输出到控制台）
     */
    public boolean sendCode(String phone, String code) {
        System.out.println("========================================");
        System.out.println("【短信验证码】");
        System.out.println("手机号: " + phone);
        System.out.println("验证码: " + code);
        System.out.println("有效期: 5分钟");
        System.out.println("========================================");
        return true;
    }
}









