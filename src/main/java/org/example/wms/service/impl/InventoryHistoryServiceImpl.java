package org.example.wms.service.impl;

import org.example.wms.entity.InventoryHistory;
import org.example.wms.mapper.InventoryHistoryMapper;
import org.example.wms.service.InventoryHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryHistoryServiceImpl implements InventoryHistoryService {

    @Autowired
    private InventoryHistoryMapper inventoryHistoryMapper;

    @Override
    public int insert(InventoryHistory record) {
        return inventoryHistoryMapper.insert(record);
    }

    @Override
    public int insertSelective(InventoryHistory record) {
        return inventoryHistoryMapper.insertSelective(record);
    }

    @Override
    public InventoryHistory selectByPrimaryKey(Long id) {
        return inventoryHistoryMapper.selectByPrimaryKey(id);
    }

    @Override
    public int deleteByPrimaryKey(Long id) {
        return inventoryHistoryMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<InventoryHistory> selectAll() {
        return inventoryHistoryMapper.selectAll();
    }

    @Override
    public List<InventoryHistory> selectByCondition(InventoryHistory condition) {
        return inventoryHistoryMapper.selectByCondition(condition);
    }

    @Override
    public List<InventoryHistory> selectByBinId(Long binId) {
        return inventoryHistoryMapper.selectByBinId(binId);
    }

    @Override
    public List<InventoryHistory> selectByRelatedOrderId(Long relatedOrderId) {
        return inventoryHistoryMapper.selectByRelatedOrderId(relatedOrderId);
    }

    @Override
    public List<InventoryHistory> selectByOperatorId(Long operatorId) {
        return inventoryHistoryMapper.selectByOperatorId(operatorId);
    }
}
