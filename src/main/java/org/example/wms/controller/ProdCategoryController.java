package org.example.wms.controller;

import org.example.wms.common.Result;
import org.example.wms.entity.ProdCategory;
import org.example.wms.service.ProdCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prodCategory")
public class ProdCategoryController {

    @Autowired
    private ProdCategoryService prodCategoryService;

    @PostMapping("/add")
    public Result<Integer> add(@RequestBody ProdCategory record) {
        try {
            // 验证分类层级不超过3级
            if (record.getParentId() != null && record.getParentId() != 0) {
                int parentLevel = prodCategoryService.getCategoryLevel(record.getParentId());
                if (parentLevel >= 3) {
                    return Result.error("分类层级不能超过3级");
                }
            }
            int result = prodCategoryService.insertSelective(record);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/update")
    public Result<Integer> update(@RequestBody ProdCategory record) {
        try {
            // 验证编辑权限
            if (record.getParentId() != null && record.getParentId() != 0) {
                prodCategoryService.validateEditPermission(record.getId(), record.getParentId());
            }
            int result = prodCategoryService.updateByPrimaryKeySelective(record);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/delete/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        try {
            int result = prodCategoryService.deleteCategoryAndChildren(id);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/get/{id}")
    public Result<ProdCategory> get(@PathVariable Long id) {
        ProdCategory record = prodCategoryService.selectByPrimaryKey(id);
        return Result.success(record);
    }

    @GetMapping
    public Result<List<ProdCategory>> list() {
        List<ProdCategory> list = prodCategoryService.selectAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<ProdCategory>> getList() {
        List<ProdCategory> list = prodCategoryService.selectAll();
        return Result.success(list);
    }

    @PostMapping("/search")
    public Result<List<ProdCategory>> search(@RequestBody ProdCategory condition) {
        List<ProdCategory> list = prodCategoryService.selectByCondition(condition);
        return Result.success(list);
    }

    @GetMapping("/children/{parentId}")
    public Result<List<ProdCategory>> getChildren(@PathVariable Long parentId) {
        List<ProdCategory> list = prodCategoryService.selectByParentId(parentId);
        return Result.success(list);
    }

    @GetMapping("/tree")
    public Result<List<ProdCategory>> getTree() {
        List<ProdCategory> tree = prodCategoryService.selectTree();
        return Result.success(tree);
    }
}