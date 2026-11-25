package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.SysMiniMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 小程序菜单Mapper
 */
@Mapper
public interface SysMiniMenuMapper extends BaseMapper<SysMiniMenu> {
    
    /**
     * 根据角色ID列表查询小程序菜单
     */
    @Select("<script>" +
            "SELECT DISTINCT m.* FROM sys_mini_menu m " +
            "INNER JOIN sys_role_mini_menu rm ON m.id = rm.mini_menu_id " +
            "WHERE rm.role_id IN " +
            "<foreach collection='roleIds' item='roleId' open='(' separator=',' close=')'>" +
            "#{roleId}" +
            "</foreach>" +
            " AND m.deleted = 0 AND m.status = 1 " +
            "ORDER BY m.sort_order" +
            "</script>")
    List<SysMiniMenu> selectMenusByRoleIds(@Param("roleIds") List<Long> roleIds);
    
    /**
     * 查询所有小程序菜单
     */
    @Select("SELECT * FROM sys_mini_menu WHERE deleted = 0 ORDER BY sort_order")
    List<SysMiniMenu> selectAllMenus();
    
    /**
     * 根据角色ID查询小程序菜单ID列表
     */
    @Select("SELECT mini_menu_id FROM sys_role_mini_menu WHERE role_id = #{roleId}")
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);
}









