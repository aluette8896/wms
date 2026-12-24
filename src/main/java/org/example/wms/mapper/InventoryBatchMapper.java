package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.InventoryBatch;
import org.example.wms.vo.InventoryBatchVO;

import java.util.List;

@Mapper
public interface InventoryBatchMapper {
    int insert(InventoryBatch record);

    int insertSelective(InventoryBatch record);

    InventoryBatch selectByPrimaryKey(Long id);

    InventoryBatch selectByBatchNo(String batchNo);

    int updateByPrimaryKeySelective(InventoryBatch record);

    int updateByPrimaryKey(InventoryBatch record);

    int deleteByPrimaryKey(Long id);

    List<InventoryBatch> selectAll();

    List<InventoryBatch> selectByCondition(InventoryBatch condition);

    List<InventoryBatch> selectByWarehouseId(Long warehouseId);

    List<InventoryBatch> selectBySkuId(Long skuId);

    InventoryBatch selectByWarehouseAndSkuAndBatch(Long warehouseId, Long skuId, String batchNo);

    List<InventoryBatchVO> selectAllWithDetails();
}