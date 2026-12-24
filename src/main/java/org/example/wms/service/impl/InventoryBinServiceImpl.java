package org.example.wms.service.impl;

import org.example.wms.entity.InventoryBin;
import org.example.wms.mapper.InventoryBinMapper;
import org.example.wms.service.InventoryBinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryBinServiceImpl implements InventoryBinService {

    @Autowired
    private InventoryBinMapper inventoryBinMapper;

    @Override
    public int insert(InventoryBin record) {
        return inventoryBinMapper.insert(record);
    }

    @Override
    public int insertSelective(InventoryBin record) {
        return inventoryBinMapper.insertSelective(record);
    }

    @Override
    public InventoryBin selectByPrimaryKey(Long id) {
        return inventoryBinMapper.selectByPrimaryKey(id);
    }

    @Override
    public int updateByPrimaryKeySelective(InventoryBin record) {
        return inventoryBinMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int updateByPrimaryKey(InventoryBin record) {
        return inventoryBinMapper.updateByPrimaryKey(record);
    }

    @Override
    public int deleteByPrimaryKey(Long id) {
        return inventoryBinMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<InventoryBin> selectAll() {
        return inventoryBinMapper.selectAll();
    }

    @Override
    public List<InventoryBin> selectByCondition(InventoryBin condition) {
        return inventoryBinMapper.selectByCondition(condition);
    }

    @Override
    public List<InventoryBin> selectByBinId(String binId) {
        return inventoryBinMapper.selectByBinId(binId);
    }

    @Override
    public List<InventoryBin> selectByBatchId(Long batchId) {
        return inventoryBinMapper.selectByBatchId(batchId);
    }
}
