package org.example.wms.service.impl;

import org.example.wms.entity.InventoryBatch;
import org.example.wms.entity.InventoryHistory;
import org.example.wms.mapper.InventoryBatchMapper;
import org.example.wms.mapper.InventoryHistoryMapper;
import org.example.wms.service.InventoryBatchService;
import org.example.wms.vo.InventoryBatchVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class InventoryBatchServiceImpl implements InventoryBatchService {

    @Autowired
    private InventoryBatchMapper inventoryBatchMapper;

    @Autowired
    private InventoryHistoryMapper inventoryHistoryMapper;

    @Override
    public int insert(InventoryBatch record) {
        return inventoryBatchMapper.insert(record);
    }

    @Override
    public int insertSelective(InventoryBatch record) {
        return inventoryBatchMapper.insertSelective(record);
    }

    @Override
    public InventoryBatch selectByPrimaryKey(Long id) {
        return inventoryBatchMapper.selectByPrimaryKey(id);
    }

    @Override
    public InventoryBatch selectByBatchNo(String batchNo) {
        return inventoryBatchMapper.selectByBatchNo(batchNo);
    }

    @Override
    public int updateByPrimaryKeySelective(InventoryBatch record) {
        return inventoryBatchMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int updateByPrimaryKey(InventoryBatch record) {
        return inventoryBatchMapper.updateByPrimaryKey(record);
    }

    @Override
    public int deleteByPrimaryKey(Long id) {
        return inventoryBatchMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<InventoryBatch> selectAll() {
        return inventoryBatchMapper.selectAll();
    }

    @Override
    public List<InventoryBatch> selectByCondition(InventoryBatch condition) {
        return inventoryBatchMapper.selectByCondition(condition);
    }

    @Override
    public List<InventoryBatch> selectByWarehouseId(Long warehouseId) {
        return inventoryBatchMapper.selectByWarehouseId(warehouseId);
    }

    @Override
    public List<InventoryBatch> selectBySkuId(Long skuId) {
        return inventoryBatchMapper.selectBySkuId(skuId);
    }

    @Override
    public List<InventoryBatchVO> selectAllWithDetails() {
        return inventoryBatchMapper.selectAllWithDetails();
    }

    @Override
    @Transactional
    public int adjustInventory(Long batchId, BigDecimal qty, String reason, Long operatorId) {
        InventoryBatch batch = inventoryBatchMapper.selectByPrimaryKey(batchId);
        if (batch == null) {
            return 0;
        }

        // 更新库存数量
        BigDecimal beforeQty = batch.getTotalQty();
        BigDecimal afterQty = beforeQty.add(qty);
        batch.setTotalQty(afterQty);
        batch.setAvailableQty(batch.getAvailableQty().add(qty));
        int result = inventoryBatchMapper.updateByPrimaryKeySelective(batch);

        // 记录库存历史
        if (result > 0) {
            InventoryHistory history = new InventoryHistory();
            history.setBinId(batch.getSkuId());
            history.setBeforeQty(beforeQty);
            history.setAfterQty(afterQty);
            history.setDiffQty(qty);
            history.setInventoryOpType("ADJUST");
            history.setRelatedOrderId(batchId);
            history.setOperationDate(new Date());
            history.setOperatorId(operatorId);
            inventoryHistoryMapper.insert(history);
        }

        return result;
    }

    @Override
    @Transactional
    public int freezeInventory(Long batchId, BigDecimal qty) {
        InventoryBatch batch = inventoryBatchMapper.selectByPrimaryKey(batchId);
        if (batch == null || batch.getAvailableQty().compareTo(qty) < 0) {
            return 0;
        }

        // 冻结库存
        batch.setAvailableQty(batch.getAvailableQty().subtract(qty));
        batch.setFrozenQty(batch.getFrozenQty().add(qty));
        return inventoryBatchMapper.updateByPrimaryKeySelective(batch);
    }

    @Override
    @Transactional
    public int unfreezeInventory(Long batchId, BigDecimal qty) {
        InventoryBatch batch = inventoryBatchMapper.selectByPrimaryKey(batchId);
        if (batch == null || batch.getFrozenQty().compareTo(qty) < 0) {
            return 0;
        }

        // 解冻库存
        batch.setAvailableQty(batch.getAvailableQty().add(qty));
        batch.setFrozenQty(batch.getFrozenQty().subtract(qty));
        return inventoryBatchMapper.updateByPrimaryKeySelective(batch);
    }

    @Override
    @Transactional
    public int inventoryCheck(Long batchId, BigDecimal actualQty, String reason, Long operatorId) {
        InventoryBatch batch = inventoryBatchMapper.selectByPrimaryKey(batchId);
        if (batch == null) {
            return 0;
        }

        // 计算差异
        BigDecimal beforeQty = batch.getTotalQty();
        BigDecimal diffQty = actualQty.subtract(beforeQty);

        // 更新库存数量
        batch.setTotalQty(actualQty);
        batch.setAvailableQty(actualQty.subtract(batch.getFrozenQty()));
        int result = inventoryBatchMapper.updateByPrimaryKeySelective(batch);

        // 记录库存历史
        if (result > 0) {
            InventoryHistory history = new InventoryHistory();
            history.setBinId(batch.getSkuId());
            history.setBeforeQty(beforeQty);
            history.setAfterQty(actualQty);
            history.setDiffQty(diffQty);
            history.setInventoryOpType("CHECK");
            history.setRelatedOrderId(batchId);
            history.setOperationDate(new Date());
            history.setOperatorId(operatorId);
            inventoryHistoryMapper.insert(history);
        }

        return result;
    }
}
