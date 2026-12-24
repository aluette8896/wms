package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.InventoryBatch;
import org.example.wms.service.InventoryBatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryBatchService inventoryBatchService;

    @GetMapping("/{id}")
    public Result<InventoryBatch> getById(@PathVariable Long id) {
        InventoryBatch inventoryBatch = inventoryBatchService.selectByPrimaryKey(id);
        if (inventoryBatch != null) {
            return Result.success(inventoryBatch);
        }
        return Result.error("库存不存在");
    }

    @GetMapping
    public Result<List<InventoryBatch>> getAll() {
        List<InventoryBatch> list = inventoryBatchService.selectAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<InventoryBatch>> getList() {
        List<InventoryBatch> list = inventoryBatchService.selectAll();
        return Result.success(list);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody InventoryBatch inventoryBatch) {
        int result = inventoryBatchService.insert(inventoryBatch);
        if (result > 0) {
            return Result.success("添加成功", result);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody InventoryBatch inventoryBatch) {
        int result = inventoryBatchService.updateByPrimaryKey(inventoryBatch);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = inventoryBatchService.deleteByPrimaryKey(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}
