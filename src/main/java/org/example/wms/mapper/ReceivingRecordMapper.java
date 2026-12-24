package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.ReceivingRecord;
import java.util.List;

@Mapper
public interface ReceivingRecordMapper {
    int insert(ReceivingRecord record);

    int insertSelective(ReceivingRecord record);

    ReceivingRecord selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ReceivingRecord record);

    int updateByPrimaryKey(ReceivingRecord record);

    int deleteByPrimaryKey(Long id);

    List<ReceivingRecord> selectAll();

    List<ReceivingRecord> selectByReceivingTaskId(Long receivingTaskId);

    List<ReceivingRecord> selectByInboundId(Long inboundId);

    List<ReceivingRecord> selectByCondition(ReceivingRecord condition);
}
