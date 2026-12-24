package org.example.wms.service;

import org.example.wms.entity.InventoryBin;

import java.util.List;

public interface InventoryBinService {
    int insert(InventoryBin record);

    int insertSelective(InventoryBin record);

    InventoryBin selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(InventoryBin record);

    int updateByPrimaryKey(InventoryBin record);

    int deleteByPrimaryKey(Long id);

    List<InventoryBin> selectAll();

    List<InventoryBin> selectByCondition(InventoryBin condition);

    List<InventoryBin> selectByBinId(String binId);

    List<InventoryBin> selectByBatchId(Long batchId);
}
