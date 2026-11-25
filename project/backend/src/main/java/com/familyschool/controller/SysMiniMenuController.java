package com.familyschool.controller;

import com.familyschool.common.Result;
import com.familyschool.entity.SysMiniMenu;
import com.familyschool.service.SysMiniMenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 小程序菜单管理Controller
 */
@Api(tags = "小程序菜单管理")
@RestController
@RequestMapping("/system/miniMenu")
public class SysMiniMenuController {
    
    @Autowired
    private SysMiniMenuService miniMenuService;
    
    @ApiOperation("获取小程序菜单树")
    @GetMapping("/tree")
    public Result<List<SysMiniMenu>> tree() {
        List<SysMiniMenu> tree = miniMenuService.getAllMenuTree();
        return Result.success(tree);
    }
    
    @ApiOperation("获取小程序菜单列表")
    @GetMapping("/list")
    public Result<List<SysMiniMenu>> list() {
        List<SysMiniMenu> list = miniMenuService.getMenuList();
        return Result.success(list);
    }
    
    @ApiOperation("获取小程序菜单详情")
    @GetMapping("/{id}")
    public Result<SysMiniMenu> getById(@PathVariable Long id) {
        SysMiniMenu menu = miniMenuService.getById(id);
        return Result.success(menu);
    }
    
    @ApiOperation("新增小程序菜单")
    @PostMapping
    public Result<Boolean> add(@RequestBody SysMiniMenu menu) {
        boolean result = miniMenuService.save(menu);
        return Result.success(result);
    }
    
    @ApiOperation("修改小程序菜单")
    @PutMapping
    public Result<Boolean> update(@RequestBody SysMiniMenu menu) {
        boolean result = miniMenuService.updateById(menu);
        return Result.success(result);
    }
    
    @ApiOperation("删除小程序菜单")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = miniMenuService.removeById(id);
        return Result.success(result);
    }
}









