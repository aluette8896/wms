package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.SysRole;
import org.example.wms.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sys/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        SysRole role = sysRoleService.getById(id);
        if (role != null) {
            return Result.success(role);
        }
        return Result.error("角色不存在");
    }

    @GetMapping
    public Result<List<SysRole>> getAll() {
        List<SysRole> list = sysRoleService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<SysRole>> getList() {
        List<SysRole> list = sysRoleService.getAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(SysRole condition, PageRequest pageRequest) {
        PageResult pageResult = sysRoleService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody SysRole role) {
        int result = sysRoleService.insert(role);
        if (result > 0) {
            return Result.success("创建成功", result);
        }
        return Result.error("创建失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody SysRole role) {
        int result = sysRoleService.update(role);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = sysRoleService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }

    @PostMapping("/assignMenu")
    public Result<Integer> assignMenu(@RequestParam Long roleId, @RequestParam Long menuId) {
        int result = sysRoleService.assignMenu(roleId, menuId);
        if (result > 0) {
            return Result.success("分配菜单成功", result);
        }
        return Result.error("分配菜单失败");
    }

    @DeleteMapping("/removeMenu")
    public Result<Integer> removeMenu(@RequestParam Long roleId, @RequestParam Long menuId) {
        int result = sysRoleService.removeMenu(roleId, menuId);
        if (result > 0) {
            return Result.success("移除菜单成功", result);
        }
        return Result.error("移除菜单失败");
    }

    @GetMapping("/menuIds/{roleId}")
    public Result<List<Long>> getMenuIdsByRoleId(@PathVariable Long roleId) {
        List<Long> menuIds = sysRoleService.getMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }
    
    @PostMapping("/assignMenus")
    public Result<Integer> assignMenus(@RequestParam Long roleId, @RequestBody List<Long> menuIds) {
        int result = sysRoleService.assignMenus(roleId, menuIds);
        if (result > 0) {
            return Result.success("批量分配菜单成功", result);
        }
        return Result.error("批量分配菜单失败");
    }
}