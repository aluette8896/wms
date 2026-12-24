package org.example.wms.service.impl;

import org.example.wms.entity.ProdTag;
import org.example.wms.entity.ProdTagSku;
import org.example.wms.mapper.ProdTagMapper;
import org.example.wms.mapper.ProdTagSkuMapper;
import org.example.wms.service.ProdTagService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ProdTagServiceImpl implements ProdTagService {

    @Autowired
    private ProdTagMapper prodTagMapper;
    
    @Autowired
    private ProdTagSkuMapper prodTagSkuMapper;

    @Override
    public int insert(ProdTag record) {
        if (record.getId() == null) {
            record.setId(generateId());
        }
        return prodTagMapper.insert(record);
    }

    @Override
    public int insertSelective(ProdTag record) {
        if (record.getId() == null) {
            record.setId(generateId());
        }
        return prodTagMapper.insertSelective(record);
    }

    @Override
    public ProdTag selectByPrimaryKey(Long id) {
        return prodTagMapper.selectByPrimaryKey(id);
    }

    @Override
    public int updateByPrimaryKeySelective(ProdTag record) {
        return prodTagMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int updateByPrimaryKey(ProdTag record) {
        return prodTagMapper.updateByPrimaryKey(record);
    }

    @Override
    public int deleteByPrimaryKey(Long id) {
        return prodTagMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<ProdTag> selectAll() {
        return prodTagMapper.selectAll();
    }

    @Override
    public List<ProdTag> selectByCondition(ProdTag condition) {
        return prodTagMapper.selectByCondition(condition);
    }

    @Override
    public PageResult<ProdTag> selectPage(ProdTag condition, PageRequest pageRequest) {
        List<ProdTag> list = prodTagMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public int addTagToProduct(Long tagId, Long skuId) {
        // 检查标签和产品是否存在
        if (prodTagMapper.selectByPrimaryKey(tagId) == null) {
            throw new RuntimeException("标签不存在");
        }
        
        // 检查是否已经关联
        List<ProdTagSku> existing = prodTagSkuMapper.selectByTagId(tagId);
        boolean isAlreadyExists = existing.stream()
                .anyMatch(item -> item.getSkuId().equals(skuId));
        
        if (isAlreadyExists) {
            return 0; // 已经关联，返回0表示没有新增
        }
        
        ProdTagSku prodTagSku = new ProdTagSku();
        prodTagSku.setId(generateId());
        prodTagSku.setTagId(tagId);
        prodTagSku.setSkuId(skuId);
        return prodTagSkuMapper.insert(prodTagSku);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public int removeTagFromProduct(Long tagId, Long skuId) {
        return prodTagSkuMapper.deleteByTagIdAndSkuId(tagId, skuId);
    }

    @Override
    public List<ProdTag> getTagsByProductId(Long skuId) {
        List<Long> tagIds = prodTagSkuMapper.selectTagIdsBySkuId(skuId);
        if (tagIds == null || tagIds.isEmpty()) {
            return List.of();
        }
        
        // 这里需要添加根据标签ID列表查询标签的方法
        // 假设ProdTagMapper有selectByIds方法
        // 如果没有，需要先在Mapper中添加该方法
        return tagIds.stream()
                .map(prodTagMapper::selectByPrimaryKey)
                .filter(tag -> tag != null)
                .collect(Collectors.toList());
    }

    private Long generateId() {
        return System.currentTimeMillis() * 10000 + ThreadLocalRandom.current().nextInt(10000);
    }
}
