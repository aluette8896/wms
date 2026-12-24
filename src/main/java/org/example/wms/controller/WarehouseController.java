package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.Warehouse;
import org.example.wms.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouse")
public class WarehouseController {

    @Autowired
    private WarehouseService warehouseService;

    @GetMapping("/{id}")
    public Result<Warehouse> getById(@PathVariable Long id) {
        Warehouse warehouse = warehouseService.getById(id);
        if (warehouse != null) {
            return Result.success(warehouse);
        }
        return Result.error("仓库不存在");
    }

    @GetMapping("/code/{code}")
    public Result<Warehouse> getByCode(@PathVariable String code) {
        Warehouse warehouse = warehouseService.getByCode(code);
        if (warehouse != null) {
            return Result.success(warehouse);
        }
        return Result.error("仓库不存在");
    }

    @GetMapping
    public Result<List<Warehouse>> getAll() {
        List<Warehouse> list = warehouseService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<Warehouse>> getList() {
        List<Warehouse> list = warehouseService.getAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(Warehouse condition, PageRequest pageRequest) {
        PageResult pageResult = warehouseService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody Warehouse warehouse) {
        try {
            int result = warehouseService.insert(warehouse);
            if (result > 0) {
                return Result.success("添加成功", result);
            }
            return Result.error("添加失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Integer> update(@RequestBody Warehouse warehouse) {
        try {
            int result = warehouseService.update(warehouse);
            if (result > 0) {
                return Result.success("更新成功", result);
            }
            return Result.error("更新失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable String id) {
        int result = warehouseService.delete(Long.parseLong(id));
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }

    @DeleteMapping("/code/{code}")
    public Result<Integer> deleteByCode(@PathVariable String code) {
        int result = warehouseService.deleteByCode(code);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }

    @DeleteMapping("/name/{name}")
    public Result<Integer> deleteByName(@PathVariable String name) {
        int result = warehouseService.deleteByName(name);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}
