package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 用户Mapper
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    
    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    SysUser selectByUsername(@Param("username") String username);
    
    /**
     * 根据手机号查询用户
     */
    @Select("SELECT * FROM sys_user WHERE phone = #{phone} AND deleted = 0")
    SysUser selectByPhone(@Param("phone") String phone);
    
    /**
     * 查询用户的角色ID列表
     */
    @Select("SELECT role_id FROM sys_user_role WHERE user_id = #{userId}")
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户类型统计人数
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE user_type = #{userType} AND deleted = 0")
    Long countByUserType(@Param("userType") Integer userType);
    
    /**
     * 按学院统计用户数
     */
    @Select("SELECT c.college_name as collegeName, COUNT(u.id) as count FROM sys_user u " +
            "LEFT JOIN org_college c ON u.college_id = c.id " +
            "WHERE u.deleted = 0 AND u.college_id IS NOT NULL " +
            "GROUP BY u.college_id, c.college_name ORDER BY count DESC LIMIT 10")
    List<Map<String, Object>> countByCollege();
}

