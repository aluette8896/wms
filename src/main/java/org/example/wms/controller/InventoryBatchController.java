package org.example.wms.controller;

import org.example.wms.common.Result;
import org.example.wms.entity.InventoryBatch;
import org.example.wms.service.InventoryBatchService;
import org.example.wms.vo.InventoryBatchVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/inventory-batch")
public class InventoryBatchController {

    @Autowired
    private InventoryBatchService inventoryBatchService;

    @PostMapping
    public Result<Integer> add(@RequestBody InventoryBatch record) {
        int result = inventoryBatchService.insert(record);
        return Result.success(result);
    }

    @PostMapping("/selective")
    public Result<Integer> addSelective(@RequestBody InventoryBatch record) {
        int result = inventoryBatchService.insertSelective(record);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<InventoryBatch> getById(@PathVariable Long id) {
        InventoryBatch result = inventoryBatchService.selectByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping("/batch-no/{batchNo}")
    public Result<InventoryBatch> getByBatchNo(@PathVariable String batchNo) {
        InventoryBatch result = inventoryBatchService.selectByBatchNo(batchNo);
        return Result.success(result);
    }

    @PutMapping
    public Result<Integer> update(@RequestBody InventoryBatch record) {
        int result = inventoryBatchService.updateByPrimaryKey(record);
        return Result.success(result);
    }

    @PutMapping("/selective")
    public Result<Integer> updateSelective(@RequestBody InventoryBatch record) {
        int result = inventoryBatchService.updateByPrimaryKeySelective(record);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = inventoryBatchService.deleteByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping
    public Result<List<InventoryBatch>> getAll() {
        List<InventoryBatch> result = inventoryBatchService.selectAll();
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<InventoryBatch>> getAllList() {
        List<InventoryBatch> result = inventoryBatchService.selectAll();
        return Result.success(result);
    }

    @GetMapping("/with-details")
    public Result<List<InventoryBatchVO>> getAllWithDetails() {
        List<InventoryBatchVO> result = inventoryBatchService.selectAllWithDetails();
        return Result.success(result);
    }

    @PostMapping("/query")
    public Result<List<InventoryBatch>> query(@RequestBody InventoryBatch condition) {
        List<InventoryBatch> result = inventoryBatchService.selectByCondition(condition);
        return Result.success(result);
    }

    @GetMapping("/warehouse/{warehouseId}")
    public Result<List<InventoryBatch>> getByWarehouseId(@PathVariable Long warehouseId) {
        List<InventoryBatch> result = inventoryBatchService.selectByWarehouseId(warehouseId);
        return Result.success(result);
    }

    @GetMapping("/sku/{skuId}")
    public Result<List<InventoryBatch>> getBySkuId(@PathVariable Long skuId) {
        List<InventoryBatch> result = inventoryBatchService.selectBySkuId(skuId);
        return Result.success(result);
    }

    @PostMapping("/adjust/{batchId}")
    public Result<Integer> adjustInventory(@PathVariable Long batchId, @RequestParam BigDecimal qty,
            @RequestParam String reason, @RequestParam Long operatorId) {
        int result = inventoryBatchService.adjustInventory(batchId, qty, reason, operatorId);
        if (result > 0) {
            return Result.success("库存调整成功", result);
        }
        return Result.error("库存调整失败");
    }

    @PostMapping("/freeze/{batchId}")
    public Result<Integer> freezeInventory(@PathVariable Long batchId, @RequestParam BigDecimal qty) {
        int result = inventoryBatchService.freezeInventory(batchId, qty);
        if (result > 0) {
            return Result.success("库存冻结成功", result);
        }
        return Result.error("库存冻结失败");
    }

    @PostMapping("/unfreeze/{batchId}")
    public Result<Integer> unfreezeInventory(@PathVariable Long batchId, @RequestParam BigDecimal qty) {
        int result = inventoryBatchService.unfreezeInventory(batchId, qty);
        if (result > 0) {
            return Result.success("库存解冻成功", result);
        }
        return Result.error("库存解冻失败");
    }

    @PostMapping("/check/{batchId}")
    public Result<Integer> inventoryCheck(@PathVariable Long batchId, @RequestParam BigDecimal actualQty,
            @RequestParam String reason, @RequestParam Long operatorId) {
        int result = inventoryBatchService.inventoryCheck(batchId, actualQty, reason, operatorId);
        if (result > 0) {
            return Result.success("库存盘点成功", result);
        }
        return Result.error("库存盘点失败");
    }
}
