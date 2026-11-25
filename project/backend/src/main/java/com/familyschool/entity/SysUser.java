package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户表
 */
@Data
@TableName("sys_user")
public class SysUser implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 用户名（学号/工号） */
    private String username;
    
    /** 密码 */
    private String password;
    
    /** 真实姓名 */
    private String realName;
    
    /** 头像路径 */
    private String avatar;
    
    /** 性别：0-未知 1-男 2-女 */
    private Integer gender;
    
    /** 手机号 */
    private String phone;
    
    /** 邮箱 */
    private String email;
    
    /** 用户类型：1-学生 2-家长 3-校级管理员 4-院级管理员 5-辅导员 6-任课教师 7-社区 */
    private Integer userType;
    
    /** 所属学校ID */
    private Long schoolId;
    
    /** 所属学院ID */
    private Long collegeId;
    
    /** 所属班级ID */
    private Long classId;
    
    /** 状态：0-禁用 1-正常 */
    private Integer status;
    
    /** 邀请码（学生专用，家长绑定用） */
    private String inviteCode;
    
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /** 删除标志 */
    @TableLogic
    private Integer deleted;
    
    /** 学院名称（非数据库字段） */
    @TableField(exist = false)
    private String collegeName;
    
    /** 班级名称（非数据库字段） */
    @TableField(exist = false)
    private String className;
    
    /** 学校名称（非数据库字段） */
    @TableField(exist = false)
    private String schoolName;
}









