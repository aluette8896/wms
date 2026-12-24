package org.example.wms.service;

import org.example.wms.entity.InventoryHistory;

import java.util.List;

public interface InventoryHistoryService {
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
