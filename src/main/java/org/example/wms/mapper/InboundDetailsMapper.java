package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.InboundDetails;
import java.util.List;

@Mapper
public interface InboundDetailsMapper {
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
