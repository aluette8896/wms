package org.example.wms.service.impl;

import org.example.wms.entity.ProdSku;
import org.example.wms.mapper.ProdSkuMapper;
import org.example.wms.service.ProdSkuService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ProdSkuServiceImpl implements ProdSkuService {

    @Autowired
    private ProdSkuMapper prodSkuMapper;

    @Override
    public int insert(ProdSku record) {
        if (record.getId() == null) {
            record.setId(generateId());
        }
        if (record.getCreateTime() == null) {
            record.setCreateTime(new Date());
        }
        return prodSkuMapper.insert(record);
    }

    @Override
    public int insertSelective(ProdSku record) {
        if (record.getId() == null) {
            record.setId(generateId());
        }
        if (record.getCreateTime() == null) {
            record.setCreateTime(new Date());
        }
        return prodSkuMapper.insertSelective(record);
    }

    @Override
    public ProdSku selectByPrimaryKey(Long id) {
        return prodSkuMapper.selectByPrimaryKey(id);
    }

    @Override
    public ProdSku selectBySkuCode(String skuCode) {
        return prodSkuMapper.selectBySkuCode(skuCode);
    }

    @Override
    public int updateByPrimaryKeySelective(ProdSku record) {
        return prodSkuMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int updateByPrimaryKey(ProdSku record) {
        return prodSkuMapper.updateByPrimaryKey(record);
    }

    @Override
    public int deleteByPrimaryKey(Long id) {
        return prodSkuMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<ProdSku> selectAll() {
        return prodSkuMapper.selectAll();
    }

    @Override
    public List<ProdSku> selectByCondition(ProdSku condition) {
        return prodSkuMapper.selectByCondition(condition);
    }

    @Override
    public List<ProdSku> selectByCategoryId(Long categoryId) {
        return prodSkuMapper.selectByCategoryId(categoryId);
    }

    @Override
    public List<ProdSku> selectByStorageTypeId(Long storageTypeId) {
        return prodSkuMapper.selectByStorageTypeId(storageTypeId);
    }

    @Override
    public List<ProdSku> selectByTagId(Long tagId) {
        return prodSkuMapper.selectByTagId(tagId);
    }

    @Override
    public PageResult<ProdSku> selectPage(ProdSku condition, PageRequest pageRequest) {
        List<ProdSku> list = prodSkuMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    private Long generateId() {
        return System.currentTimeMillis() * 10000 + ThreadLocalRandom.current().nextInt(10000);
    }
}
