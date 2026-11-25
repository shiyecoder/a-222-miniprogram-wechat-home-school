package com.familyschool.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 登录DTO
 */
@Data
@ApiModel("登录参数")
public class LoginDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @ApiModelProperty("用户名")
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @ApiModelProperty("密码")
    @NotBlank(message = "密码不能为空")
    private String password;
    
    @ApiModelProperty("登录类型：web/mini")
    private String loginType = "web";
}









