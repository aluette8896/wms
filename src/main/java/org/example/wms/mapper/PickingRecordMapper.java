package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.PickingRecord;
import java.util.List;

@Mapper
public interface PickingRecordMapper {
    int insert(PickingRecord record);

    int insertSelective(PickingRecord record);

    PickingRecord selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(PickingRecord record);

    int updateByPrimaryKey(PickingRecord record);

    int deleteByPrimaryKey(Long id);

    List<PickingRecord> selectAll();

    List<PickingRecord> selectByPickingTaskId(Long pickingTaskId);

    List<PickingRecord> selectByOutboundId(Long outboundId);

    List<PickingRecord> selectByCondition(PickingRecord condition);
}
