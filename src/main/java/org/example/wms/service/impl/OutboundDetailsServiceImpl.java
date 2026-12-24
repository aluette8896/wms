package org.example.wms.service.impl;

import org.example.wms.entity.OutboundDetails;
import org.example.wms.mapper.OutboundDetailsMapper;
import org.example.wms.service.OutboundDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OutboundDetailsServiceImpl implements OutboundDetailsService {

    @Autowired
    private OutboundDetailsMapper outboundDetailsMapper;

    @Override
    public int insert(OutboundDetails record) {
        return outboundDetailsMapper.insert(record);
    }

    @Override
    public int insertSelective(OutboundDetails record) {
        return outboundDetailsMapper.insertSelective(record);
    }

    @Override
    public OutboundDetails selectByPrimaryKey(Long id) {
        return outboundDetailsMapper.selectByPrimaryKey(id);
    }

    @Override
    public int updateByPrimaryKeySelective(OutboundDetails record) {
        return outboundDetailsMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int updateByPrimaryKey(OutboundDetails record) {
        return outboundDetailsMapper.updateByPrimaryKey(record);
    }

    @Override
    public int deleteByPrimaryKey(Long id) {
        return outboundDetailsMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<OutboundDetails> selectAll() {
        return outboundDetailsMapper.selectAll();
    }

    @Override
    public List<OutboundDetails> selectByOutboundId(Long outboundId) {
        return outboundDetailsMapper.selectByOutboundId(outboundId);
    }

    @Override
    public List<OutboundDetails> selectByCondition(OutboundDetails condition) {
        return outboundDetailsMapper.selectByCondition(condition);
    }
}
