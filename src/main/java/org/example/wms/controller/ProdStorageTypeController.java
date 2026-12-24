package org.example.wms.controller;

import org.example.wms.common.Result;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.entity.ProdStorageType;
import org.example.wms.service.ProdStorageTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prodStorageType")
public class ProdStorageTypeController {

    @Autowired
    private ProdStorageTypeService prodStorageTypeService;

    @PostMapping
    public Result<Integer> add(@RequestBody ProdStorageType record) {
        int result = prodStorageTypeService.insert(record);
        if (result > 0) {
            return Result.success("添加成功", result);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody ProdStorageType record) {
        int result = prodStorageTypeService.update(record);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = prodStorageTypeService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }

    @GetMapping("/{id}")
    public Result<ProdStorageType> get(@PathVariable Long id) {
        ProdStorageType record = prodStorageTypeService.getById(id);
        if (record != null) {
            return Result.success(record);
        }
        return Result.error("存放类型不存在");
    }

    @GetMapping
    public Result<List<ProdStorageType>> list() {
        List<ProdStorageType> list = prodStorageTypeService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<ProdStorageType>> getList() {
        List<ProdStorageType> list = prodStorageTypeService.getAll();
        return Result.success(list);
    }
    
    @GetMapping("/page")
    public Result<PageResult> getPage(ProdStorageType condition, PageRequest pageRequest) {
        PageResult pageResult = prodStorageTypeService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }
    
    @PostMapping("/search")
    public Result<List<ProdStorageType>> search(@RequestBody ProdStorageType condition) {
        List<ProdStorageType> list = prodStorageTypeService.getByCondition(condition);
        return Result.success(list);
    }
}