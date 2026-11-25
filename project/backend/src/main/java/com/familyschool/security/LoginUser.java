package com.familyschool.security;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录用户信息
 */
@Data
public class LoginUser implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /** 用户ID */
    private Long userId;
    
    /** 用户名 */
    private String username;
    
    /** 用户类型 */
    private Integer userType;
    
    /** 学校ID */
    private Long schoolId;
    
    /** 学院ID */
    private Long collegeId;
}









