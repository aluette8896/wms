package org.example.wms.controller;

import org.example.wms.common.Result;
import org.example.wms.entity.InventoryBin;
import org.example.wms.service.InventoryBinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory-bin")
public class InventoryBinController {

    @Autowired
    private InventoryBinService inventoryBinService;

    @PostMapping
    public Result<Integer> add(@RequestBody InventoryBin record) {
        int result = inventoryBinService.insert(record);
        return Result.success(result);
    }

    @PostMapping("/selective")
    public Result<Integer> addSelective(@RequestBody InventoryBin record) {
        int result = inventoryBinService.insertSelective(record);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<InventoryBin> getById(@PathVariable Long id) {
        InventoryBin result = inventoryBinService.selectByPrimaryKey(id);
        return Result.success(result);
    }

    @PutMapping
    public Result<Integer> update(@RequestBody InventoryBin record) {
        int result = inventoryBinService.updateByPrimaryKey(record);
        return Result.success(result);
    }

    @PutMapping("/selective")
    public Result<Integer> updateSelective(@RequestBody InventoryBin record) {
        int result = inventoryBinService.updateByPrimaryKeySelective(record);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = inventoryBinService.deleteByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping
    public Result<List<InventoryBin>> getAll() {
        List<InventoryBin> result = inventoryBinService.selectAll();
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<InventoryBin>> getAllList() {
        List<InventoryBin> result = inventoryBinService.selectAll();
        return Result.success(result);
    }

    @PostMapping("/query")
    public Result<List<InventoryBin>> query(@RequestBody InventoryBin condition) {
        List<InventoryBin> result = inventoryBinService.selectByCondition(condition);
        return Result.success(result);
    }

    @GetMapping("/bin/{binId}")
    public Result<List<InventoryBin>> getByBinId(@PathVariable String binId) {
        List<InventoryBin> result = inventoryBinService.selectByBinId(binId);
        return Result.success(result);
    }

    @GetMapping("/batch/{batchId}")
    public Result<List<InventoryBin>> getByBatchId(@PathVariable Long batchId) {
        List<InventoryBin> result = inventoryBinService.selectByBatchId(batchId);
        return Result.success(result);
    }
}
