package org.example.wms.service.impl;

import org.example.wms.entity.InboundDetails;
import org.example.wms.mapper.InboundDetailsMapper;
import org.example.wms.service.InboundDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InboundDetailsServiceImpl implements InboundDetailsService {

  @Autowired
  private InboundDetailsMapper inboundDetailsMapper;

  @Override
  public int insert(InboundDetails record) {
    return inboundDetailsMapper.insert(record);
  }

  @Override
  public int insertSelective(InboundDetails record) {
    return inboundDetailsMapper.insertSelective(record);
  }

  @Override
  public InboundDetails selectByPrimaryKey(Long id) {
    return inboundDetailsMapper.selectByPrimaryKey(id);
  }

  @Override
  public int updateByPrimaryKeySelective(InboundDetails record) {
    return inboundDetailsMapper.updateByPrimaryKeySelective(record);
  }

  @Override
  public int updateByPrimaryKey(InboundDetails record) {
    return inboundDetailsMapper.updateByPrimaryKey(record);
  }

  @Override
  public int deleteByPrimaryKey(Long id) {
    return inboundDetailsMapper.deleteByPrimaryKey(id);
  }

  @Override
  public List<InboundDetails> selectAll() {
    return inboundDetailsMapper.selectAll();
  }

  @Override
  public List<InboundDetails> selectByInboundId(Long inboundId) {
    return inboundDetailsMapper.selectByInboundId(inboundId);
  }

  @Override
  public List<InboundDetails> selectByCondition(InboundDetails condition) {
    return inboundDetailsMapper.selectByCondition(condition);
  }
}
