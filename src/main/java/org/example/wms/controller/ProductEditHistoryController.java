package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.ProductEditHistory;
import org.example.wms.service.ProductEditHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-edit-history")
public class ProductEditHistoryController {

    @Autowired
    private ProductEditHistoryService productEditHistoryService;

    @GetMapping("/{id}")
    public Result<ProductEditHistory> getById(@PathVariable Long id) {
        ProductEditHistory productEditHistory = productEditHistoryService.getById(id);
        if (productEditHistory != null) {
            return Result.success(productEditHistory);
        }
        return Result.error("产品编辑历史不存在");
    }

    @GetMapping
    public Result<List<ProductEditHistory>> getAll() {
        List<ProductEditHistory> list = productEditHistoryService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<ProductEditHistory>> getList() {
        List<ProductEditHistory> list = productEditHistoryService.getAll();
        return Result.success(list);
    }

    @GetMapping("/sku/{skuId}")
    public Result<List<ProductEditHistory>> getBySkuId(@PathVariable Long skuId) {
        List<ProductEditHistory> list = productEditHistoryService.getBySkuId(skuId);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(ProductEditHistory condition, PageRequest pageRequest) {
        PageResult pageResult = productEditHistoryService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody ProductEditHistory productEditHistory) {
        int result = productEditHistoryService.insert(productEditHistory);
        if (result > 0) {
            return Result.success("添加成功", result);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody ProductEditHistory productEditHistory) {
        int result = productEditHistoryService.update(productEditHistory);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = productEditHistoryService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}
