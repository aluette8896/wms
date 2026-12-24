package org.example.wms.service.impl;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.entity.Supplier;
import org.example.wms.mapper.SupplierMapper;
import org.example.wms.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierServiceImpl implements SupplierService {

    @Autowired
    private SupplierMapper supplierMapper;

    @Override
    public int insert(Supplier record) {
        return supplierMapper.insertSelective(record);
    }

    @Override
    public int update(Supplier record) {
        return supplierMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return supplierMapper.deleteByPrimaryKey(id);
    }

    @Override
    public Supplier getById(Long id) {
        return supplierMapper.selectByPrimaryKey(id);
    }

    @Override
    public Supplier getByCode(String code) {
        return supplierMapper.selectByCode(code);
    }

    @Override
    public List<Supplier> getAll() {
        return supplierMapper.selectAll();
    }

    @Override
    public List<Supplier> getByCondition(Supplier condition) {
        return supplierMapper.selectByCondition(condition);
    }

    @Override
    public PageResult getPage(Supplier condition, PageRequest pageRequest) {
        List<Supplier> list = supplierMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }
}
