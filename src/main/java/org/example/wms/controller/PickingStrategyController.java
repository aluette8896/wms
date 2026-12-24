package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.PickingStrategy;
import org.example.wms.service.PickingStrategyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/picking-strategy")
public class PickingStrategyController {

    @Autowired
    private PickingStrategyService pickingStrategyService;

    @GetMapping("/{id}")
    public Result<PickingStrategy> getById(@PathVariable Long id) {
        PickingStrategy pickingStrategy = pickingStrategyService.getById(id);
        if (pickingStrategy != null) {
            return Result.success(pickingStrategy);
        }
        return Result.error("拣货策略不存在");
    }

    @GetMapping("/code/{code}")
    public Result<PickingStrategy> getByCode(@PathVariable String code) {
        PickingStrategy pickingStrategy = pickingStrategyService.getByCode(code);
        if (pickingStrategy != null) {
            return Result.success(pickingStrategy);
        }
        return Result.error("拣货策略不存在");
    }

    @GetMapping
    public Result<List<PickingStrategy>> getAll() {
        List<PickingStrategy> list = pickingStrategyService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<PickingStrategy>> getList() {
        List<PickingStrategy> list = pickingStrategyService.getAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(PickingStrategy condition, PageRequest pageRequest) {
        PageResult pageResult = pickingStrategyService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody PickingStrategy pickingStrategy) {
        int result = pickingStrategyService.insert(pickingStrategy);
        if (result > 0) {
            return Result.success("添加成功", result);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody PickingStrategy pickingStrategy) {
        int result = pickingStrategyService.update(pickingStrategy);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = pickingStrategyService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}
