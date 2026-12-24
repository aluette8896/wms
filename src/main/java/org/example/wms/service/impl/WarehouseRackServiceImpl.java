package org.example.wms.service.impl;

import org.example.wms.entity.WarehouseRack;
import org.example.wms.mapper.WarehouseRackMapper;
import org.example.wms.service.WarehouseRackService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WarehouseRackServiceImpl implements WarehouseRackService {

    @Autowired
    private WarehouseRackMapper warehouseRackMapper;

    @Override
    public WarehouseRack getById(Long id) {
        return warehouseRackMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<WarehouseRack> getByWarehouseId(Long warehouseId) {
        return warehouseRackMapper.selectByWarehouseId(warehouseId);
    }

    @Override
    public List<WarehouseRack> getByZoneId(Long zoneId) {
        return warehouseRackMapper.selectByZoneId(zoneId);
    }

    @Override
    public List<WarehouseRack> getAll() {
        return warehouseRackMapper.selectAll();
    }

    @Override
    public PageResult<WarehouseRack> getPage(WarehouseRack condition, PageRequest pageRequest) {
        List<WarehouseRack> list = warehouseRackMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int insert(WarehouseRack record) {
        // 验证：如果是双排货架，必须设置位置和关联货架
        validateDoubleRack(record);
        return warehouseRackMapper.insert(record);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int update(WarehouseRack record) {
        // 验证：如果是双排货架，必须设置位置和关联货架
        validateDoubleRack(record);
        return warehouseRackMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int delete(Long id) {
        return warehouseRackMapper.deleteByPrimaryKey(id);
    }

    /**
     * 验证双排货架的位置和关联货架
     */
    private void validateDoubleRack(WarehouseRack rack) {
        if (rack.getIsDouble() != null && rack.getIsDouble()) {
            if (rack.getPositionInDouble() == null || rack.getPositionInDouble().trim().isEmpty()) {
                throw new RuntimeException("双排货架必须设置位置");
            }
            if (rack.getRelatedRack() == null) {
                throw new RuntimeException("双排货架必须设置关联货架");
            }
        }
    }
}