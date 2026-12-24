package org.example.wms.service;

import org.example.wms.entity.InventoryBatch;
import org.example.wms.vo.InventoryBatchVO;

import java.util.List;

public interface InventoryBatchService {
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

    List<InventoryBatchVO> selectAllWithDetails();

    /**
     * 调整库存数量
     * 
     * @param batchId    库存批次ID
     * @param qty        调整数量（正数为增加，负数为减少）
     * @param reason     调整原因
     * @param operatorId 操作人ID
     * @return 调整结果
     */
    int adjustInventory(Long batchId, java.math.BigDecimal qty, String reason, Long operatorId);

    /**
     * 冻结库存
     * 
     * @param batchId 库存批次ID
     * @param qty     冻结数量
     * @return 冻结结果
     */
    int freezeInventory(Long batchId, java.math.BigDecimal qty);

    /**
     * 解冻库存
     * 
     * @param batchId 库存批次ID
     * @param qty     解冻数量
     * @return 解冻结果
     */
    int unfreezeInventory(Long batchId, java.math.BigDecimal qty);

    /**
     * 盘点库存
     * 
     * @param batchId    库存批次ID
     * @param actualQty  实际数量
     * @param reason     盘点原因
     * @param operatorId 操作人ID
     * @return 盘点结果
     */
    int inventoryCheck(Long batchId, java.math.BigDecimal actualQty, String reason, Long operatorId);
}
