package org.example.wms.controller;

import org.example.wms.common.Result;
import org.example.wms.entity.InventorySummary;
import org.example.wms.service.InventorySummaryService;
import org.example.wms.dto.StorageQueryDto;
import org.example.wms.vo.InventoryDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory-summary")
public class InventorySummaryController {

    @Autowired
    private InventorySummaryService inventorySummaryService;

    @PostMapping
    public Result<Integer> add(@RequestBody InventorySummary record) {
        int result = inventorySummaryService.insert(record);
        return Result.success(result);
    }

    @PostMapping("/selective")
    public Result<Integer> addSelective(@RequestBody InventorySummary record) {
        int result = inventorySummaryService.insertSelective(record);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<InventorySummary> getById(@PathVariable Long id) {
        InventorySummary result = inventorySummaryService.selectByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping("/sku/{skuId}")
    public Result<InventorySummary> getBySkuId(@PathVariable Long skuId) {
        InventorySummary result = inventorySummaryService.selectBySkuId(skuId);
        return Result.success(result);
    }

    @PutMapping
    public Result<Integer> update(@RequestBody InventorySummary record) {
        int result = inventorySummaryService.updateByPrimaryKey(record);
        return Result.success(result);
    }

    @PutMapping("/selective")
    public Result<Integer> updateSelective(@RequestBody InventorySummary record) {
        int result = inventorySummaryService.updateByPrimaryKeySelective(record);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = inventorySummaryService.deleteByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping
    public Result<List<InventorySummary>> getAll() {
        List<InventorySummary> result = inventorySummaryService.selectAll();
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<InventorySummary>> getAllList() {
        List<InventorySummary> result = inventorySummaryService.selectAll();
        return Result.success(result);
    }

    @PostMapping("/query")
    public Result<List<InventorySummary>> query(@RequestBody InventorySummary condition) {
        List<InventorySummary> result = inventorySummaryService.selectByCondition(condition);
        return Result.success(result);
    }

    @PostMapping("/export")
    public org.springframework.http.ResponseEntity<byte[]> exportInventoryData(
            @RequestBody InventorySummary condition) {
        byte[] excelData = inventorySummaryService.exportInventoryData(condition);
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentDispositionFormData("attachment",
                "inventory_data_" + new java.util.Date().getTime() + ".xlsx");
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM);
        return new org.springframework.http.ResponseEntity<>(excelData, headers,
                org.springframework.http.HttpStatus.OK);
    }

    @PostMapping("/details")
    public Result<List<InventoryDetailVO>> getInventoryDetails(@RequestBody StorageQueryDto queryDto) {
        List<InventoryDetailVO> result = inventorySummaryService.getInventoryDetails(queryDto);
        return Result.success(result);
    }

    @PostMapping("/details/export")
    public org.springframework.http.ResponseEntity<byte[]> exportInventoryDetails(
            @RequestBody StorageQueryDto queryDto) {
        byte[] excelData = inventorySummaryService.exportInventoryDetails(queryDto);
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentDispositionFormData("attachment",
                "inventory_details_" + new java.util.Date().getTime() + ".xlsx");
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM);
        return new org.springframework.http.ResponseEntity<>(excelData, headers,
                org.springframework.http.HttpStatus.OK);
    }
}
