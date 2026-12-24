package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.SysUser;
import org.example.wms.service.SysUserService;
import org.example.wms.vo.SysUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sys/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }

    @GetMapping("/username/{username}")
    public Result<SysUser> getByUsername(@PathVariable String username) {
        SysUser user = sysUserService.getByUsername(username);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }

    @GetMapping
    public Result<List<SysUser>> getAll() {
        List<SysUser> list = sysUserService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<SysUser>> getList() {
        List<SysUser> list = sysUserService.getAll();
        return Result.success(list);
    }

    @GetMapping("/withRole")
    public Result<List<SysUserVO>> getAllWithRole() {
        List<SysUserVO> list = sysUserService.getAllWithRole();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(SysUser condition, PageRequest pageRequest) {
        PageResult pageResult = sysUserService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody SysUser user) {
        int result = sysUserService.insert(user);
        if (result > 0) {
            return Result.success("创建成功", result);
        }
        return Result.error("创建失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody SysUser user) {
        int result = sysUserService.update(user);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = sysUserService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }

    @PostMapping("/assignRole")
    public Result<Integer> assignRole(@RequestParam Long userId, @RequestParam Long roleId) {
        int result = sysUserService.assignRole(userId, roleId);
        if (result > 0) {
            return Result.success("分配角色成功", result);
        }
        return Result.error("分配角色失败");
    }

    @DeleteMapping("/removeRole")
    public Result<Integer> removeRole(@RequestParam Long userId, @RequestParam Long roleId) {
        int result = sysUserService.removeRole(userId, roleId);
        if (result > 0) {
            return Result.success("移除角色成功", result);
        }
        return Result.error("移除角色失败");
    }
    
    @PostMapping("/assignRoles")
    public Result<Integer> assignRoles(@RequestParam Long userId, @RequestBody List<Long> roleIds) {
        int result = sysUserService.assignRoles(userId, roleIds);
        if (result > 0) {
            return Result.success("批量分配角色成功", result);
        }
        return Result.error("批量分配角色失败");
    }
    
    @PostMapping("/resetPassword")
    public Result<Integer> resetPassword(@RequestParam Long userId, @RequestParam String newPassword) {
        int result = sysUserService.resetPassword(userId, newPassword);
        if (result > 0) {
            return Result.success("重置密码成功", result);
        }
        return Result.error("重置密码失败");
    }
    
    @PutMapping("/status")
    public Result<Integer> updateStatus(@RequestParam Long userId, @RequestParam String status) {
        int result = sysUserService.updateStatus(userId, status);
        if (result > 0) {
            return Result.success("更新用户状态成功", result);
        }
        return Result.error("更新用户状态失败");
    }
}
