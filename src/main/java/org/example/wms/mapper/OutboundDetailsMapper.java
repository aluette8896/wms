package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.OutboundDetails;
import java.util.List;

@Mapper
public interface OutboundDetailsMapper {
    int insert(OutboundDetails record);
    int insertSelective(OutboundDetails record);
    OutboundDetails selectByPrimaryKey(Long id);
    int updateByPrimaryKeySelective(OutboundDetails record);
    int updateByPrimaryKey(OutboundDetails record);
    int deleteByPrimaryKey(Long id);
    List<OutboundDetails> selectAll();
    List<OutboundDetails> selectByOutboundId(Long outboundId);
    List<OutboundDetails> selectByCondition(OutboundDetails condition);
}
