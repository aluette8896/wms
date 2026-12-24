package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.WarehouseBin;
import org.example.wms.service.WarehouseBinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouse/bin")
public class WarehouseBinController {

    @Autowired
    private WarehouseBinService warehouseBinService;

    @GetMapping("/{id}")
    public Result<WarehouseBin> getById(@PathVariable Long id) {
        WarehouseBin bin = warehouseBinService.getById(id);
        if (bin != null) {
            return Result.success(bin);
        }
        return Result.error("库位不存在");
    }

    @GetMapping("/code/{code}")
    public Result<WarehouseBin> getByCode(@PathVariable String code) {
        WarehouseBin bin = warehouseBinService.getByCode(code);
        if (bin != null) {
            return Result.success(bin);
        }
        return Result.error("库位不存在");
    }

    @GetMapping("/warehouse/{warehouseId}")
    public Result<List<WarehouseBin>> getByWarehouseId(@PathVariable Long warehouseId) {
        List<WarehouseBin> list = warehouseBinService.getByWarehouseId(warehouseId);
        return Result.success(list);
    }

    @GetMapping("/zone/{zoneId}")
    public Result<List<WarehouseBin>> getByZoneId(@PathVariable Long zoneId) {
        List<WarehouseBin> list = warehouseBinService.getByZoneId(zoneId);
        return Result.success(list);
    }

    @GetMapping("/rack/{rackId}")
    public Result<List<WarehouseBin>> getByRackId(@PathVariable Long rackId) {
        List<WarehouseBin> list = warehouseBinService.getByRackId(rackId);
        return Result.success(list);
    }

    @GetMapping
    public Result<List<WarehouseBin>> getAll() {
        List<WarehouseBin> list = warehouseBinService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<WarehouseBin>> getList() {
        List<WarehouseBin> list = warehouseBinService.getAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(WarehouseBin condition, PageRequest pageRequest) {
        PageResult pageResult = warehouseBinService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody WarehouseBin bin) {
        int result = warehouseBinService.insert(bin);
        if (result > 0) {
            return Result.success("创建成功", result);
        }
        return Result.error("创建失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody WarehouseBin bin) {
        int result = warehouseBinService.update(bin);
        return Result.success("更新成功", result);
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = warehouseBinService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }

    @PostMapping("/batch-generate")
    public Result<Integer> batchGenerateBins(@RequestParam Long rackId, @RequestParam int columns,
            @RequestParam int layers) {
        try {
            int count = warehouseBinService.batchGenerateBins(rackId, columns, layers);
            if (count > 0) {
                return Result.success("批量生成库位成功", count);
            }
            return Result.error("批量生成库位失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}