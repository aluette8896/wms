package org.example.wms.service.impl;

import org.example.wms.entity.Unit;
import org.example.wms.mapper.UnitMapper;
import org.example.wms.service.UnitService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UnitServiceImpl implements UnitService {

    @Autowired
    private UnitMapper unitMapper;

    @Override
    public Unit getById(Long id) {
        return unitMapper.selectByPrimaryKey(id);
    }

    @Override
    public Unit getByCode(String code) {
        return unitMapper.selectByCode(code);
    }

    @Override
    public List<Unit> getAll() {
        return unitMapper.selectAll();
    }

    @Override
    public List<Unit> getByCondition(Unit condition) {
        return unitMapper.selectByCondition(condition);
    }

    @Override
    public PageResult<Unit> getPage(Unit condition, PageRequest pageRequest) {
        List<Unit> list = unitMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public int insert(Unit record) {
        return unitMapper.insert(record);
    }

    @Override
    public int update(Unit record) {
        return unitMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return unitMapper.deleteByPrimaryKey(id);
    }
}
