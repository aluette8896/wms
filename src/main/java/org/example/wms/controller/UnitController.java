package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.Unit;
import org.example.wms.service.UnitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/unit")
public class UnitController {

    @Autowired
    private UnitService unitService;

    @GetMapping("/{id}")
    public Result<Unit> getById(@PathVariable Long id) {
        Unit unit = unitService.getById(id);
        if (unit != null) {
            return Result.success(unit);
        }
        return Result.error("单位不存在");
    }

    @GetMapping("/code/{code}")
    public Result<Unit> getByCode(@PathVariable String code) {
        Unit unit = unitService.getByCode(code);
        if (unit != null) {
            return Result.success(unit);
        }
        return Result.error("单位不存在");
    }

    @GetMapping
    public Result<List<Unit>> getAll() {
        List<Unit> list = unitService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<Unit>> getList() {
        List<Unit> list = unitService.getAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(Unit condition, PageRequest pageRequest) {
        PageResult pageResult = unitService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping("/search")
    public Result<List<Unit>> search(@RequestBody Unit condition) {
        List<Unit> list = unitService.getByCondition(condition);
        return Result.success(list);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody Unit unit) {
        int result = unitService.insert(unit);
        if (result > 0) {
            return Result.success("添加成功", result);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody Unit unit) {
        int result = unitService.update(unit);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = unitService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}
