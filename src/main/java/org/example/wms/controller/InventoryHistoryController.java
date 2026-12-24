package org.example.wms.controller;

import org.example.wms.common.Result;
import org.example.wms.entity.InventoryHistory;
import org.example.wms.service.InventoryHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory-history")
public class InventoryHistoryController {

    @Autowired
    private InventoryHistoryService inventoryHistoryService;

    @PostMapping
    public Result<Integer> add(@RequestBody InventoryHistory record) {
        int result = inventoryHistoryService.insert(record);
        return Result.success(result);
    }

    @PostMapping("/selective")
    public Result<Integer> addSelective(@RequestBody InventoryHistory record) {
        int result = inventoryHistoryService.insertSelective(record);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<InventoryHistory> getById(@PathVariable Long id) {
        InventoryHistory result = inventoryHistoryService.selectByPrimaryKey(id);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = inventoryHistoryService.deleteByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping
    public Result<List<InventoryHistory>> getAll() {
        List<InventoryHistory> result = inventoryHistoryService.selectAll();
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<InventoryHistory>> getAllList() {
        List<InventoryHistory> result = inventoryHistoryService.selectAll();
        return Result.success(result);
    }

    @PostMapping("/query")
    public Result<List<InventoryHistory>> query(@RequestBody InventoryHistory condition) {
        List<InventoryHistory> result = inventoryHistoryService.selectByCondition(condition);
        return Result.success(result);
    }

    @GetMapping("/bin/{binId}")
    public Result<List<InventoryHistory>> getByBinId(@PathVariable Long binId) {
        List<InventoryHistory> result = inventoryHistoryService.selectByBinId(binId);
        return Result.success(result);
    }

    @GetMapping("/order/{relatedOrderId}")
    public Result<List<InventoryHistory>> getByRelatedOrderId(@PathVariable Long relatedOrderId) {
        List<InventoryHistory> result = inventoryHistoryService.selectByRelatedOrderId(relatedOrderId);
        return Result.success(result);
    }

    @GetMapping("/operator/{operatorId}")
    public Result<List<InventoryHistory>> getByOperatorId(@PathVariable Long operatorId) {
        List<InventoryHistory> result = inventoryHistoryService.selectByOperatorId(operatorId);
        return Result.success(result);
    }
}
