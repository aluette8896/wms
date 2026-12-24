package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.WarehouseZone;
import org.example.wms.service.WarehouseZoneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouse/zone")
public class WarehouseZoneController {

    @Autowired
    private WarehouseZoneService warehouseZoneService;

    @GetMapping("/{id}")
    public Result<WarehouseZone> getById(@PathVariable Long id) {
        WarehouseZone zone = warehouseZoneService.getById(id);
        if (zone != null) {
            return Result.success(zone);
        }
        return Result.error("库区不存在");
    }

    @GetMapping("/warehouse/{warehouseId}")
    public Result<List<WarehouseZone>> getByWarehouseId(@PathVariable Long warehouseId) {
        List<WarehouseZone> list = warehouseZoneService.getByWarehouseId(warehouseId);
        return Result.success(list);
    }

    @GetMapping
    public Result<List<WarehouseZone>> getAll() {
        List<WarehouseZone> list = warehouseZoneService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<WarehouseZone>> getList() {
        List<WarehouseZone> list = warehouseZoneService.getAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(WarehouseZone condition, PageRequest pageRequest) {
        PageResult pageResult = warehouseZoneService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody WarehouseZone zone) {
        try {
            int result = warehouseZoneService.insert(zone);
            if (result > 0) {
                return Result.success("创建成功", result);
            }
            return Result.error("创建失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Integer> update(@RequestBody WarehouseZone zone) {
        try {
            int result = warehouseZoneService.update(zone);
            return Result.success("更新成功", result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = warehouseZoneService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}