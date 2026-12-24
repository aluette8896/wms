package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.InventoryBin;

import java.util.List;

@Mapper
public interface InventoryBinMapper {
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

    InventoryBin selectByBinIdAndBatchId(String binId, Long batchId);

    List<InventoryBin> selectBySkuId(Long skuId);
}