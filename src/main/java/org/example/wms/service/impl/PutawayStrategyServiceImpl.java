package org.example.wms.service.impl;

import org.example.wms.entity.PutawayStrategy;
import org.example.wms.mapper.PutawayStrategyMapper;
import org.example.wms.service.PutawayStrategyService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PutawayStrategyServiceImpl implements PutawayStrategyService {

    @Autowired
    private PutawayStrategyMapper putawayStrategyMapper;

    @Override
    public PutawayStrategy getById(Long id) {
        return putawayStrategyMapper.selectByPrimaryKey(id);
    }

    @Override
    public PutawayStrategy getByCode(String code) {
        return putawayStrategyMapper.selectByCode(code);
    }

    @Override
    public List<PutawayStrategy> getAll() {
        return putawayStrategyMapper.selectAll();
    }

    @Override
    public PageResult<PutawayStrategy> getPage(PutawayStrategy condition, PageRequest pageRequest) {
        List<PutawayStrategy> list = putawayStrategyMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public int insert(PutawayStrategy record) {
        return putawayStrategyMapper.insert(record);
    }

    @Override
    public int update(PutawayStrategy record) {
        return putawayStrategyMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return putawayStrategyMapper.deleteByPrimaryKey(id);
    }
}
