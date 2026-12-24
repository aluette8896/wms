package org.example.wms.controller;

import org.example.wms.common.Result;
import org.example.wms.entity.ProdTag;
import org.example.wms.mapper.ProdTagSkuMapper;
import org.example.wms.service.ProdTagService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.vo.ProdTagVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/prodTag")
public class ProdTagController {

    @Autowired
    private ProdTagService prodTagService;

    @Autowired
    private ProdTagSkuMapper prodTagSkuMapper;

    @PostMapping("/add")
    public Result<Integer> add(@RequestBody ProdTag record) {
        int result = prodTagService.insertSelective(record);
        return Result.success(result);
    }

    @PostMapping
    public Result<Integer> addRest(@RequestBody ProdTag record) {
        int result = prodTagService.insertSelective(record);
        return Result.success(result);
    }

    @PostMapping("/update")
    public Result<Integer> update(@RequestBody ProdTag record) {
        int result = prodTagService.updateByPrimaryKeySelective(record);
        return Result.success(result);
    }

    @PutMapping
    public Result<Integer> updateRest(@RequestBody ProdTag record) {
        int result = prodTagService.updateByPrimaryKeySelective(record);
        return Result.success(result);
    }

    @GetMapping("/delete/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        prodTagSkuMapper.deleteByTagId(id);
        int result = prodTagService.deleteByPrimaryKey(id);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Integer> deleteRest(@PathVariable Long id) {
        prodTagSkuMapper.deleteByTagId(id);
        int result = prodTagService.deleteByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping("/get/{id}")
    public Result<ProdTag> get(@PathVariable Long id) {
        ProdTag record = prodTagService.selectByPrimaryKey(id);
        return Result.success(record);
    }

    @GetMapping("/{id}")
    public Result<ProdTag> getRest(@PathVariable Long id) {
        ProdTag record = prodTagService.selectByPrimaryKey(id);
        return Result.success(record);
    }

    @GetMapping
    public Result<List<ProdTag>> list() {
        List<ProdTag> list = prodTagService.selectAll();
        return Result.success(list);
    }

    @GetMapping("/withProduct")
    public Result<List<ProdTagVO>> listWithProduct() {
        List<ProdTag> list = prodTagService.selectAll();
        List<ProdTagVO> result = new ArrayList<>();
        for (ProdTag tag : list) {
            ProdTagVO vo = new ProdTagVO();
            vo.setId(String.valueOf(tag.getId()));
            vo.setTagName(tag.getTagName());
            vo.setEnableInventoryWarning(tag.getIsInventoryAlertEnabled());
            List<Long> skuIds = prodTagSkuMapper.selectSkuIdsByTagId(tag.getId());
            if (skuIds != null && !skuIds.isEmpty()) {
                vo.setProductId(String.valueOf(skuIds.get(0)));
            }
            result.add(vo);
        }
        return Result.success(result);
    }

    @PostMapping("/withProduct")
    public Result<Integer> addWithProduct(@RequestBody ProdTagVO record) {
        ProdTag tag = new ProdTag();
        tag.setId(parseLong(record.getId()));
        tag.setTagName(record.getTagName());
        tag.setIsInventoryAlertEnabled(record.getEnableInventoryWarning());
        int result = prodTagService.insertSelective(tag);
        Long skuId = parseLong(record.getProductId());
        if (skuId != null && tag.getId() != null) {
            prodTagService.addTagToProduct(tag.getId(), skuId);
        }
        return Result.success(result);
    }

    @PutMapping("/withProduct")
    public Result<Integer> updateWithProduct(@RequestBody ProdTagVO record) {
        ProdTag tag = new ProdTag();
        tag.setId(parseLong(record.getId()));
        tag.setTagName(record.getTagName());
        tag.setIsInventoryAlertEnabled(record.getEnableInventoryWarning());
        int result = prodTagService.updateByPrimaryKeySelective(tag);
        Long tagId = parseLong(record.getId());
        Long skuId = parseLong(record.getProductId());
        if (tagId != null) {
            prodTagSkuMapper.deleteByTagId(tagId);
            if (skuId != null) {
                prodTagService.addTagToProduct(tagId, skuId);
            }
        }
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<List<ProdTag>> getList() {
        List<ProdTag> list = prodTagService.selectAll();
        return Result.success(list);
    }

    @PostMapping("/search")
    public Result<List<ProdTag>> search(@RequestBody ProdTag condition) {
        List<ProdTag> list = prodTagService.selectByCondition(condition);
        return Result.success(list);
    }

    @PostMapping("/searchWithProduct")
    public Result<List<ProdTagVO>> searchWithProduct(@RequestBody ProdTagVO condition) {
        ProdTag query = new ProdTag();
        query.setTagName(condition.getTagName());
        List<ProdTag> list = prodTagService.selectByCondition(query);
        List<ProdTagVO> result = new ArrayList<>();
        for (ProdTag tag : list) {
            ProdTagVO vo = new ProdTagVO();
            vo.setId(String.valueOf(tag.getId()));
            vo.setTagName(tag.getTagName());
            vo.setEnableInventoryWarning(tag.getIsInventoryAlertEnabled());
            List<Long> skuIds = prodTagSkuMapper.selectSkuIdsByTagId(tag.getId());
            if (skuIds != null && !skuIds.isEmpty()) {
                vo.setProductId(String.valueOf(skuIds.get(0)));
            }
            result.add(vo);
        }
        return Result.success(result);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(ProdTag condition, PageRequest pageRequest) {
        PageResult pageResult = prodTagService.selectPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping("/addTagToProduct")
    public Result<Integer> addTagToProduct(@RequestParam Long tagId, @RequestParam Long skuId) {
        int result = prodTagService.addTagToProduct(tagId, skuId);
        return Result.success(result);
    }

    @PostMapping("/removeTagFromProduct")
    public Result<Integer> removeTagFromProduct(@RequestParam Long tagId, @RequestParam Long skuId) {
        int result = prodTagService.removeTagFromProduct(tagId, skuId);
        return Result.success(result);
    }

    @GetMapping("/getTagsByProductId/{skuId}")
    public Result<List<ProdTag>> getTagsByProductId(@PathVariable Long skuId) {
        List<ProdTag> list = prodTagService.getTagsByProductId(skuId);
        return Result.success(list);
    }

    private Long parseLong(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return Long.valueOf(trimmed);
    }
}
