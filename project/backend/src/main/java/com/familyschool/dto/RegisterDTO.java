package com.familyschool.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 注册DTO
 */
@Data
@ApiModel("注册参数")
public class RegisterDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @ApiModelProperty("用户名（学号/工号）")
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @ApiModelProperty("密码")
    @NotBlank(message = "密码不能为空")
    private String password;
    
    @ApiModelProperty("真实姓名")
    @NotBlank(message = "真实姓名不能为空")
    private String realName;
    
    @ApiModelProperty("用户类型：1-学生 2-家长 3-校级管理员 4-院级管理员 5-辅导员 6-任课教师 7-社区")
    @NotNull(message = "用户类型不能为空")
    private Integer userType;
    
    @ApiModelProperty("学校ID")
    private Long schoolId;
    
    @ApiModelProperty("学院ID")
    private Long collegeId;
    
    @ApiModelProperty("班级ID")
    private Long classId;
    
    @ApiModelProperty("手机号")
    private String phone;
    
    @ApiModelProperty("验证码")
    private String code;
    
    @ApiModelProperty("邀请码（家长绑定学生用）")
    private String inviteCode;
}









