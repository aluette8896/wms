package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.SysMenu;
import org.example.wms.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sys/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        SysMenu menu = sysMenuService.getById(id);
        if (menu != null) {
            return Result.success(menu);
        }
        return Result.error("菜单不存在");
    }

    @GetMapping
    public Result<List<SysMenu>> getAll() {
        List<SysMenu> list = sysMenuService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<SysMenu>> getList() {
        List<SysMenu> list = sysMenuService.getAll();
        return Result.success(list);
    }

    @GetMapping("/tree")
    public Result<List<SysMenu>> getTree() {
        List<SysMenu> tree = sysMenuService.getTree();
        return Result.success(tree);
    }

    @GetMapping("/role/{roleId}")
    public Result<List<SysMenu>> getByRoleId(@PathVariable Long roleId) {
        List<SysMenu> list = sysMenuService.getByRoleId(roleId);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(SysMenu condition, PageRequest pageRequest) {
        PageResult pageResult = sysMenuService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody SysMenu menu) {
        int result = sysMenuService.insert(menu);
        if (result > 0) {
            return Result.success("创建成功", result);
        }
        return Result.error("创建失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody SysMenu menu) {
        int result = sysMenuService.update(menu);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = sysMenuService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}