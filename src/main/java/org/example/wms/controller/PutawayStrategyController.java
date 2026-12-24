package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.PutawayStrategy;
import org.example.wms.service.PutawayStrategyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/putaway-strategy")
public class PutawayStrategyController {

    @Autowired
    private PutawayStrategyService putawayStrategyService;

    @GetMapping("/{id}")
    public Result<PutawayStrategy> getById(@PathVariable Long id) {
        PutawayStrategy putawayStrategy = putawayStrategyService.getById(id);
        if (putawayStrategy != null) {
            return Result.success(putawayStrategy);
        }
        return Result.error("上架策略不存在");
    }

    @GetMapping("/code/{code}")
    public Result<PutawayStrategy> getByCode(@PathVariable String code) {
        PutawayStrategy putawayStrategy = putawayStrategyService.getByCode(code);
        if (putawayStrategy != null) {
            return Result.success(putawayStrategy);
        }
        return Result.error("上架策略不存在");
    }

    @GetMapping
    public Result<List<PutawayStrategy>> getAll() {
        List<PutawayStrategy> list = putawayStrategyService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<PutawayStrategy>> getList() {
        List<PutawayStrategy> list = putawayStrategyService.getAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(PutawayStrategy condition, PageRequest pageRequest) {
        PageResult pageResult = putawayStrategyService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody PutawayStrategy putawayStrategy) {
        int result = putawayStrategyService.insert(putawayStrategy);
        if (result > 0) {
            return Result.success("添加成功", result);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody PutawayStrategy putawayStrategy) {
        int result = putawayStrategyService.update(putawayStrategy);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = putawayStrategyService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}
