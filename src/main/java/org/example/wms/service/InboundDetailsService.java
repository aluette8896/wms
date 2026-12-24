package org.example.wms.service;

import org.example.wms.entity.InboundDetails;

import java.util.List;

public interface InboundDetailsService {
    int insert(InboundDetails record);

    int insertSelective(InboundDetails record);

    InboundDetails selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(InboundDetails record);

    int updateByPrimaryKey(InboundDetails record);

    int deleteByPrimaryKey(Long id);

    List<InboundDetails> selectAll();

    List<InboundDetails> selectByInboundId(Long inboundId);

    List<InboundDetails> selectByCondition(InboundDetails condition);
}
