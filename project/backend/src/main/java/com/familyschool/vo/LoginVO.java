package com.familyschool.vo;

import com.familyschool.entity.SysMenu;
import com.familyschool.entity.SysMiniMenu;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 登录返回VO
 */
@Data
@ApiModel("登录返回信息")
public class LoginVO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @ApiModelProperty("用户ID")
    private Long userId;
    
    @ApiModelProperty("用户名")
    private String username;
    
    @ApiModelProperty("真实姓名")
    private String realName;
    
    @ApiModelProperty("头像")
    private String avatar;
    
    @ApiModelProperty("用户类型")
    private Integer userType;
    
    @ApiModelProperty("学校ID")
    private Long schoolId;
    
    @ApiModelProperty("学院ID")
    private Long collegeId;
    
    @ApiModelProperty("班级ID")
    private Long classId;
    
    @ApiModelProperty("Token")
    private String token;
    
    @ApiModelProperty("Web菜单列表")
    private List<SysMenu> menus;
    
    @ApiModelProperty("小程序菜单列表")
    private List<SysMiniMenu> miniMenus;
    
    @ApiModelProperty("权限列表")
    private List<String> permissions;
}









