package com.familyschool.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.SysRole;
import com.familyschool.service.SysRoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理Controller
 */
@Api(tags = "角色管理")
@RestController
@RequestMapping("/system/role")
public class SysRoleController {
    
    @Autowired
    private SysRoleService roleService;
    
    @ApiOperation("分页查询角色")
    @GetMapping("/page")
    public Result<PageResult<SysRole>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            SysRole query) {
        Page<SysRole> page = new Page<>(current, size);
        Page<SysRole> result = roleService.pageRoles(page, query);
        PageResult<SysRole> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("获取所有角色")
    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        List<SysRole> list = roleService.list();
        return Result.success(list);
    }
    
    @ApiOperation("获取角色详情")
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        SysRole role = roleService.getById(id);
        return Result.success(role);
    }
    
    @ApiOperation("获取角色Web菜单ID列表")
    @GetMapping("/{id}/menus")
    public Result<List<Long>> getRoleMenus(@PathVariable Long id) {
        List<Long> menuIds = roleService.getRoleMenuIds(id);
        return Result.success(menuIds);
    }
    
    @ApiOperation("获取角色小程序菜单ID列表")
    @GetMapping("/{id}/miniMenus")
    public Result<List<Long>> getRoleMiniMenus(@PathVariable Long id) {
        List<Long> menuIds = roleService.getRoleMiniMenuIds(id);
        return Result.success(menuIds);
    }
    
    @ApiOperation("新增角色")
    @PostMapping
    public Result<Boolean> add(@RequestBody SysRole role,
                               @RequestParam(required = false) List<Long> menuIds,
                               @RequestParam(required = false) List<Long> miniMenuIds) {
        try {
            boolean result = roleService.createRole(role, menuIds, miniMenuIds);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("修改角色")
    @PutMapping
    public Result<Boolean> update(@RequestBody SysRole role,
                                  @RequestParam(required = false) List<Long> menuIds,
                                  @RequestParam(required = false) List<Long> miniMenuIds) {
        try {
            boolean result = roleService.updateRole(role, menuIds, miniMenuIds);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("删除角色")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean result = roleService.deleteRole(id);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}









