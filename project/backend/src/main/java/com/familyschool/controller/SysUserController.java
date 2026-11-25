package com.familyschool.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.SysUser;
import com.familyschool.service.SysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理Controller
 */
@Api(tags = "用户管理")
@RestController
@RequestMapping("/system/user")
public class SysUserController {
    
    @Autowired
    private SysUserService userService;
    
    @ApiOperation("分页查询用户")
    @GetMapping("/page")
    public Result<PageResult<SysUser>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String userTypes,
            SysUser query) {
        Page<SysUser> page = new Page<>(current, size);
        Page<SysUser> result = userService.pageUsers(page, query, userTypes);
        PageResult<SysUser> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("获取用户详情")
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }
    
    @ApiOperation("获取用户角色ID列表")
    @GetMapping("/{id}/roles")
    public Result<List<Long>> getUserRoles(@PathVariable Long id) {
        List<Long> roleIds = userService.getUserRoleIds(id);
        return Result.success(roleIds);
    }
    
    @ApiOperation("新增用户")
    @PostMapping
    public Result<Boolean> add(@RequestBody SysUser user, @RequestParam(required = false) List<Long> roleIds) {
        try {
            boolean result = userService.createUser(user, roleIds);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("修改用户")
    @PutMapping
    public Result<Boolean> update(@RequestBody SysUser user, @RequestParam(required = false) List<Long> roleIds) {
        try {
            boolean result = userService.updateUser(user, roleIds);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("删除用户")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            boolean result = userService.deleteUser(id);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("重置密码")
    @PutMapping("/{id}/resetPassword")
    public Result<Boolean> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        try {
            boolean result = userService.resetPassword(id, newPassword);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @ApiOperation("修改状态")
    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        boolean result = userService.updateById(user);
        return Result.success(result);
    }
}









