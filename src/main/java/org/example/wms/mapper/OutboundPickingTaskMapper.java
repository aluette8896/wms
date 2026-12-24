package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.OutboundPickingTask;
import java.util.List;

@Mapper
public interface OutboundPickingTaskMapper {
    int insert(OutboundPickingTask record);
    int insertSelective(OutboundPickingTask record);
    OutboundPickingTask selectByPrimaryKey(Long id);
    int updateByPrimaryKeySelective(OutboundPickingTask record);
    int updateByPrimaryKey(OutboundPickingTask record);
    int deleteByPrimaryKey(Long id);
    List<OutboundPickingTask> selectAll();
    List<OutboundPickingTask> selectByOutboundId(Long outboundId);
    List<OutboundPickingTask> selectByCondition(OutboundPickingTask condition);
}
