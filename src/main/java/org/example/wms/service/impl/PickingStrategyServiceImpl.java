package org.example.wms.service.impl;

import org.example.wms.entity.PickingStrategy;
import org.example.wms.mapper.PickingStrategyMapper;
import org.example.wms.service.PickingStrategyService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PickingStrategyServiceImpl implements PickingStrategyService {

    @Autowired
    private PickingStrategyMapper pickingStrategyMapper;

    @Override
    public PickingStrategy getById(Long id) {
        return pickingStrategyMapper.selectByPrimaryKey(id);
    }

    @Override
    public PickingStrategy getByCode(String code) {
        return pickingStrategyMapper.selectByCode(code);
    }

    @Override
    public List<PickingStrategy> getAll() {
        return pickingStrategyMapper.selectAll();
    }

    @Override
    public PageResult<PickingStrategy> getPage(PickingStrategy condition, PageRequest pageRequest) {
        List<PickingStrategy> list = pickingStrategyMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public int insert(PickingStrategy record) {
        return pickingStrategyMapper.insert(record);
    }

    @Override
    public int update(PickingStrategy record) {
        return pickingStrategyMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return pickingStrategyMapper.deleteByPrimaryKey(id);
    }
}
