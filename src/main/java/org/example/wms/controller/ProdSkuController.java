package org.example.wms.controller;

import org.example.wms.common.Result;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.entity.ProdSku;
import org.example.wms.service.ProdSkuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prodSku")
public class ProdSkuController {

    @Autowired
    private ProdSkuService prodSkuService;

    @PostMapping("/add")
    public Result<Integer> add(@RequestBody ProdSku record) {
        int result = prodSkuService.insertSelective(record);
        return Result.success(result);
    }

    @PostMapping("/update")
    public Result<Integer> update(@RequestBody ProdSku record) {
        int result = prodSkuService.updateByPrimaryKeySelective(record);
        return Result.success(result);
    }

    @GetMapping("/delete/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = prodSkuService.deleteByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping("/get/{id}")
    public Result<ProdSku> get(@PathVariable Long id) {
        ProdSku record = prodSkuService.selectByPrimaryKey(id);
        return Result.success(record);
    }

    @GetMapping("/getBySkuCode/{skuCode}")
    public Result<ProdSku> getBySkuCode(@PathVariable String skuCode) {
        ProdSku record = prodSkuService.selectBySkuCode(skuCode);
        return Result.success(record);
    }

    @GetMapping
    public Result<List<ProdSku>> list() {
        List<ProdSku> list = prodSkuService.selectAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<ProdSku>> getList() {
        List<ProdSku> list = prodSkuService.selectAll();
        return Result.success(list);
    }

    @PostMapping("/search")
    public Result<List<ProdSku>> search(@RequestBody ProdSku condition) {
        List<ProdSku> list = prodSkuService.selectByCondition(condition);
        return Result.success(list);
    }

    @GetMapping("/category/{categoryId}")
    public Result<List<ProdSku>> getByCategory(@PathVariable Long categoryId) {
        List<ProdSku> list = prodSkuService.selectByCategoryId(categoryId);
        return Result.success(list);
    }

    @GetMapping("/storageType/{storageTypeId}")
    public Result<List<ProdSku>> getByStorageType(@PathVariable Long storageTypeId) {
        List<ProdSku> list = prodSkuService.selectByStorageTypeId(storageTypeId);
        return Result.success(list);
    }

    @GetMapping("/tag/{tagId}")
    public Result<List<ProdSku>> getByTag(@PathVariable Long tagId) {
        List<ProdSku> list = prodSkuService.selectByTagId(tagId);
        return Result.success(list);
    }
    
    @GetMapping("/page")
    public Result<PageResult> getPage(ProdSku condition, PageRequest pageRequest) {
        PageResult pageResult = prodSkuService.selectPage(condition, pageRequest);
        return Result.success(pageResult);
    }
}