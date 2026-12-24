package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.InboundReceivingTask;
import org.example.wms.vo.InboundReceivingTaskVO;
import java.util.List;

@Mapper
public interface InboundReceivingTaskMapper {
    List<InboundReceivingTaskVO> selectAllWithDetails();

    int insert(InboundReceivingTask record);

    int insertSelective(InboundReceivingTask record);

    InboundReceivingTask selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(InboundReceivingTask record);

    int updateByPrimaryKey(InboundReceivingTask record);

    int deleteByPrimaryKey(Long id);

    List<InboundReceivingTask> selectAll();

    List<InboundReceivingTask> selectByInboundId(Long inboundId);

    List<InboundReceivingTask> selectByCondition(InboundReceivingTask condition);
}
