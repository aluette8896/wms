package org.example.wms.service.impl;

import org.example.wms.entity.WarehouseZone;
import org.example.wms.mapper.WarehouseZoneMapper;
import org.example.wms.service.WarehouseZoneService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WarehouseZoneServiceImpl implements WarehouseZoneService {

    @Autowired
    private WarehouseZoneMapper warehouseZoneMapper;

    @Override
    public WarehouseZone getById(Long id) {
        return warehouseZoneMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<WarehouseZone> getByWarehouseId(Long warehouseId) {
        return warehouseZoneMapper.selectByWarehouseId(warehouseId);
    }

    @Override
    public WarehouseZone getByName(String zoneName) {
        return warehouseZoneMapper.selectByName(zoneName);
    }

    @Override
    public List<WarehouseZone> getAll() {
        return warehouseZoneMapper.selectAll();
    }

    @Override
    public PageResult<WarehouseZone> getPage(WarehouseZone condition, PageRequest pageRequest) {
        List<WarehouseZone> list = warehouseZoneMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int insert(WarehouseZone record) {
        // 检查库区名称是否唯一
        WarehouseZone existingZone = warehouseZoneMapper.selectByName(record.getZoneName());
        if (existingZone != null) {
            // 库区名称已存在，返回错误
            throw new RuntimeException("库区名称已存在");
        }
        return warehouseZoneMapper.insert(record);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int update(WarehouseZone record) {
        // 检查库区名称是否唯一（排除当前记录）
        WarehouseZone existingZone = warehouseZoneMapper.selectByName(record.getZoneName());
        if (existingZone != null && !existingZone.getId().equals(record.getId())) {
            // 库区名称已存在，返回错误
            throw new RuntimeException("库区名称已存在");
        }
        return warehouseZoneMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int delete(Long id) {
        WarehouseZone zone = warehouseZoneMapper.selectByPrimaryKey(id);
        if (zone != null) {
            zone.setIsEnabled(false); // 设置为不可用
            return warehouseZoneMapper.updateByPrimaryKeySelective(zone);
        }
        return 0;
    }
}