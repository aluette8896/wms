package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.Supplier;
import org.example.wms.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supplier")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @GetMapping("/{id}")
    public Result<Supplier> getById(@PathVariable Long id) {
        Supplier supplier = supplierService.getById(id);
        if (supplier != null) {
            return Result.success(supplier);
        }
        return Result.error("供应商不存在");
    }

    @GetMapping("/code/{code}")
    public Result<Supplier> getByCode(@PathVariable String code) {
        Supplier supplier = supplierService.getByCode(code);
        if (supplier != null) {
            return Result.success(supplier);
        }
        return Result.error("供应商不存在");
    }

    @GetMapping
    public Result<List<Supplier>> getAll() {
        List<Supplier> list = supplierService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<Supplier>> getList() {
        List<Supplier> list = supplierService.getAll();
        return Result.success(list);
    }

    @PostMapping("/search")
    public Result<List<Supplier>> search(@RequestBody Supplier condition) {
        List<Supplier> list = supplierService.getByCondition(condition);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(Supplier condition, PageRequest pageRequest) {
        PageResult pageResult = supplierService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody Supplier supplier) {
        int result = supplierService.insert(supplier);
        if (result > 0) {
            return Result.success("添加成功", result);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody Supplier supplier) {
        int result = supplierService.update(supplier);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = supplierService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}
