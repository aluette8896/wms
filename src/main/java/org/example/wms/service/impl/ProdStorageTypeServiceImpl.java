package org.example.wms.service.impl;

import org.example.wms.entity.ProdStorageType;
import org.example.wms.mapper.ProdStorageTypeMapper;
import org.example.wms.service.ProdStorageTypeService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ProdStorageTypeServiceImpl implements ProdStorageTypeService {

    @Autowired
    private ProdStorageTypeMapper prodStorageTypeMapper;

    @Override
    public ProdStorageType getById(Long id) {
        return prodStorageTypeMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<ProdStorageType> getAll() {
        return prodStorageTypeMapper.selectAll();
    }

    @Override
    public int insert(ProdStorageType record) {
        if (record.getId() == null) {
            record.setId(generateId());
        }
        return prodStorageTypeMapper.insertSelective(record);
    }

    @Override
    public int update(ProdStorageType record) {
        return prodStorageTypeMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return prodStorageTypeMapper.deleteByPrimaryKey(id);
    }

    @Override
    public PageResult<ProdStorageType> getPage(ProdStorageType condition, PageRequest pageRequest) {
        List<ProdStorageType> list = prodStorageTypeMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public List<ProdStorageType> getByCondition(ProdStorageType condition) {
        return prodStorageTypeMapper.selectByCondition(condition);
    }

    private Long generateId() {
        return System.currentTimeMillis() * 10000 + ThreadLocalRandom.current().nextInt(10000);
    }
}
