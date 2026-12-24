package org.example.wms.service.impl;

import org.example.wms.entity.WarehouseBin;
import org.example.wms.entity.WarehouseRack;
import org.example.wms.mapper.WarehouseBinMapper;
import org.example.wms.service.WarehouseBinService;
import org.example.wms.service.WarehouseRackService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WarehouseBinServiceImpl implements WarehouseBinService {

    @Autowired
    private WarehouseBinMapper warehouseBinMapper;
    
    @Autowired
    private WarehouseRackService warehouseRackService;

    @Override
    public WarehouseBin getById(Long id) {
        return warehouseBinMapper.selectByPrimaryKey(id);
    }

    @Override
    public WarehouseBin getByCode(String code) {
        return warehouseBinMapper.selectByCode(code);
    }

    @Override
    public List<WarehouseBin> getByWarehouseId(Long warehouseId) {
        return warehouseBinMapper.selectByWarehouseId(warehouseId);
    }

    @Override
    public List<WarehouseBin> getByZoneId(Long zoneId) {
        return warehouseBinMapper.selectByZoneId(zoneId);
    }

    @Override
    public List<WarehouseBin> getByRackId(Long rackId) {
        return warehouseBinMapper.selectByRackId(rackId);
    }

    @Override
    public List<WarehouseBin> getAll() {
        return warehouseBinMapper.selectAll();
    }

    @Override
    public PageResult<WarehouseBin> getPage(WarehouseBin condition, PageRequest pageRequest) {
        List<WarehouseBin> list = warehouseBinMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int insert(WarehouseBin record) {
        return warehouseBinMapper.insert(record);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int update(WarehouseBin record) {
        return warehouseBinMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int delete(Long id) {
        return warehouseBinMapper.deleteByPrimaryKey(id);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public int batchGenerateBins(Long rackId, int columns, int layers) {
        // 获取货架信息
        WarehouseRack rack = warehouseRackService.getById(rackId);
        if (rack == null) {
            throw new RuntimeException("货架不存在");
        }
        
        int count = 0;
        String rackName = rack.getRackName();
        
        // 根据列数和层数批量生成库位
        for (int col = 1; col <= columns; col++) {
            for (int layer = 1; layer <= layers; layer++) {
                WarehouseBin bin = new WarehouseBin();
                // 库位编号格式：货架号-列数-层数（例如：A1-3-1）
                bin.setBinName(rackName + "-" + col + "-" + layer);
                // 设置仓库ID和库区ID
                bin.setWarehouseId(rack.getWarehouseId());
                bin.setZoneId(rack.getZoneId());
                // 设置货架类型
                bin.setRackType(rack.getRackType());
                // 设置默认属性
                bin.setIsEnabled(true);
                bin.setBinType("NORMAL");
                bin.setMaximumCapcity(new java.math.BigDecimal(100));
                bin.setCapcityUnit("lb"); // 使用lb作为单位
                bin.setStorageRule("FIFO"); // 默认存储规则
                // 插入库位
                count += warehouseBinMapper.insert(bin);
            }
        }
        return count;
    }
}