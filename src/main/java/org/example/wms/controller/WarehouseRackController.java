package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.WarehouseRack;
import org.example.wms.service.WarehouseRackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouse/rack")
public class WarehouseRackController {

    @Autowired
    private WarehouseRackService warehouseRackService;

    @GetMapping("/{id}")
    public Result<WarehouseRack> getById(@PathVariable Long id) {
        WarehouseRack rack = warehouseRackService.getById(id);
        if (rack != null) {
            return Result.success(rack);
        }
        return Result.error("货架不存在");
    }

    @GetMapping("/warehouse/{warehouseId}")
    public Result<List<WarehouseRack>> getByWarehouseId(@PathVariable Long warehouseId) {
        List<WarehouseRack> list = warehouseRackService.getByWarehouseId(warehouseId);
        return Result.success(list);
    }

    @GetMapping("/zone/{zoneId}")
    public Result<List<WarehouseRack>> getByZoneId(@PathVariable Long zoneId) {
        List<WarehouseRack> list = warehouseRackService.getByZoneId(zoneId);
        return Result.success(list);
    }

    @GetMapping
    public Result<List<WarehouseRack>> getAll() {
        List<WarehouseRack> list = warehouseRackService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<WarehouseRack>> getList() {
        List<WarehouseRack> list = warehouseRackService.getAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(WarehouseRack condition, PageRequest pageRequest) {
        PageResult pageResult = warehouseRackService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody WarehouseRack rack) {
        try {
            int result = warehouseRackService.insert(rack);
            if (result > 0) {
                return Result.success("创建成功", result);
            }
            return Result.error("创建失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Integer> update(@RequestBody WarehouseRack rack) {
        try {
            int result = warehouseRackService.update(rack);
            return Result.success("更新成功", result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = warehouseRackService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}