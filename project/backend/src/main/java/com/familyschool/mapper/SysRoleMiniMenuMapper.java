package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.SysRoleMiniMenu;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 角色小程序菜单关联Mapper
 */
@Mapper
public interface SysRoleMiniMenuMapper extends BaseMapper<SysRoleMiniMenu> {
    
    /**
     * 根据角色ID删除关联
     */
    @Delete("DELETE FROM sys_role_mini_menu WHERE role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);
}









