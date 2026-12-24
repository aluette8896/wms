package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.InventoryHistory;

import java.util.List;

@Mapper
public interface InventoryHistoryMapper {
    int insert(InventoryHistory record);

    int insertSelective(InventoryHistory record);

    InventoryHistory selectByPrimaryKey(Long id);

    int deleteByPrimaryKey(Long id);

    List<InventoryHistory> selectAll();

    List<InventoryHistory> selectByCondition(InventoryHistory condition);

    List<InventoryHistory> selectByBinId(Long binId);

    List<InventoryHistory> selectByRelatedOrderId(Long relatedOrderId);

    List<InventoryHistory> selectByOperatorId(Long operatorId);
}