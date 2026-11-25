package com.familyschool.controller;

import com.familyschool.common.Result;
import com.familyschool.entity.SysMenu;
import com.familyschool.service.SysMenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Web菜单管理Controller
 */
@Api(tags = "Web菜单管理")
@RestController
@RequestMapping("/system/menu")
public class SysMenuController {
    
    @Autowired
    private SysMenuService menuService;
    
    @ApiOperation("获取菜单树")
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        List<SysMenu> tree = menuService.getAllMenuTree();
        return Result.success(tree);
    }
    
    @ApiOperation("获取菜单列表")
    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        List<SysMenu> list = menuService.getMenuList();
        return Result.success(list);
    }
    
    @ApiOperation("获取菜单详情")
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        SysMenu menu = menuService.getById(id);
        return Result.success(menu);
    }
    
    @ApiOperation("新增菜单")
    @PostMapping
    public Result<Boolean> add(@RequestBody SysMenu menu) {
        boolean result = menuService.save(menu);
        return Result.success(result);
    }
    
    @ApiOperation("修改菜单")
    @PutMapping
    public Result<Boolean> update(@RequestBody SysMenu menu) {
        boolean result = menuService.updateById(menu);
        return Result.success(result);
    }
    
    @ApiOperation("删除菜单")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = menuService.removeById(id);
        return Result.success(result);
    }
}









