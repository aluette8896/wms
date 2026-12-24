package org.example.wms.service.impl;

import org.example.wms.dto.OutboundDTO;
import org.example.wms.dto.OutboundDetailDTO;
import org.example.wms.entity.*;
import org.example.wms.mapper.*;
import org.example.wms.service.OutboundService;
import org.example.wms.service.PickingRecordService;
import org.example.wms.vo.OutboundVO;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class OutboundServiceImpl implements OutboundService {

    @Autowired
    private OutboundMapper outboundMapper;

    @Autowired
    private OutboundDetailsMapper outboundDetailsMapper;

    @Autowired
    private OutboundPickingTaskMapper outboundPickingTaskMapper;

    @Autowired
    private InventoryBatchMapper inventoryBatchMapper;

    @Autowired
    private InventoryBinMapper inventoryBinMapper;

    @Autowired
    private InventoryHistoryMapper inventoryHistoryMapper;

    @Autowired
    private PickingRecordService pickingRecordService;

    @Override
    public Outbound getById(Long id) {
        return outboundMapper.selectByPrimaryKey(id);
    }

    @Override
    public Outbound getByNo(String outboundNo) {
        return outboundMapper.selectByNo(outboundNo);
    }

    @Override
    public List<Outbound> getAll() {
        return outboundMapper.selectAll();
    }

    @Override
    public PageResult<Outbound> getPage(Outbound condition, PageRequest pageRequest) {
        List<Outbound> list = outboundMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    @Transactional
    public int insert(OutboundDTO outboundDTO) {
        Outbound outbound = new Outbound();
        BeanUtils.copyProperties(outboundDTO, outbound);

        // Manual ID generation
        outbound.setId(System.currentTimeMillis() + (long) (Math.random() * 10000));

        // 生成唯一出库单号: OUT+日期+流水号
        String prefix = "OUT" + new java.text.SimpleDateFormat("yyyyMMdd").format(new Date());
        String maxOutboundNo = outboundMapper.selectMaxOutboundNoByPrefix(prefix);
        String sequence = "0001";
        if (maxOutboundNo != null && maxOutboundNo.length() > 10) {
            String currentSeq = maxOutboundNo.substring(10);
            sequence = String.format("%04d", Integer.parseInt(currentSeq) + 1);
        }
        String outboundNo = prefix + sequence;
        outbound.setOutboundNo(outboundNo);

        outbound.setCreateTime(new Date());
        outbound.setUpdateTime(new Date());
        outbound.setOutboundStatus("PENDING");
        outboundMapper.insert(outbound);

        if (outboundDTO.getDetails() != null) {
            for (OutboundDetailDTO detailDTO : outboundDTO.getDetails()) {
                OutboundDetails detail = new OutboundDetails();
                BeanUtils.copyProperties(detailDTO, detail);
                detail.setOutboundId(outbound.getId());
                outboundDetailsMapper.insert(detail);
            }
        }

        return 1;
    }

    @Override
    public int update(Outbound record) {
        return outboundMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return outboundMapper.deleteByPrimaryKey(id);
    }

    @Override
    @Transactional
    public int confirmOutbound(Long outboundId) {
        Outbound outbound = outboundMapper.selectByPrimaryKey(outboundId);
        if (outbound == null) {
            return 0;
        }

        List<OutboundDetails> details = outboundDetailsMapper.selectByOutboundId(outboundId);
        for (OutboundDetails detail : details) {
            InventoryBatch batch = inventoryBatchMapper.selectByWarehouseAndSkuAndBatch(
                    outbound.getWarehouseId(), detail.getSkuId(), null);
            if (batch == null || batch.getAvailableQty().compareTo(detail.getOutQty()) < 0) {
                return 0;
            }
        }

        for (OutboundDetails detail : details) {
            InventoryBatch batch = inventoryBatchMapper.selectByWarehouseAndSkuAndBatch(
                    outbound.getWarehouseId(), detail.getSkuId(), null);
            if (batch != null) {
                batch.setAvailableQty(batch.getAvailableQty().subtract(detail.getOutQty()));
                batch.setTotalQty(batch.getTotalQty().subtract(detail.getOutQty()));
                if (batch.getTotalQty().compareTo(BigDecimal.ZERO) <= 0) {
                    inventoryBatchMapper.deleteByPrimaryKey(batch.getId());
                } else {
                    inventoryBatchMapper.updateByPrimaryKeySelective(batch);
                }
            }

            InventoryHistory history = new InventoryHistory();
            history.setBinId(detail.getSkuId());
            history.setBeforeQty(detail.getOutQty());
            history.setAfterQty(BigDecimal.ZERO);
            history.setDiffQty(detail.getOutQty().negate());
            history.setInventoryOpType("OUT");
            history.setRelatedOrderId(outboundId);
            history.setOperationDate(new Date());
            history.setOperatorId(outbound.getCreateBy());
            inventoryHistoryMapper.insert(history);
        }

        // 更新出库单状态为已确认
        outbound.setOutboundStatus("CONFIRMED");
        return outboundMapper.updateByPrimaryKeySelective(outbound);
    }

    @Override
    @Transactional
    public int cancelOutbound(Long outboundId) {
        Outbound outbound = outboundMapper.selectByPrimaryKey(outboundId);
        if (outbound == null) {
            return 0;
        }

        // 只有处于PENDING或CONFIRMED状态的出库单才能被取消
        if (!"PENDING".equals(outbound.getOutboundStatus()) && !"CONFIRMED".equals(outbound.getOutboundStatus())) {
            return 0;
        }

        List<OutboundDetails> details = outboundDetailsMapper.selectByOutboundId(outboundId);
        for (OutboundDetails detail : details) {
            // 查找对应的库存批次
            List<InventoryBatch> batches = inventoryBatchMapper.selectByWarehouseId(outbound.getWarehouseId());
            InventoryBatch batch = null;
            if (batches != null && !batches.isEmpty()) {
                for (InventoryBatch b : batches) {
                    if (b.getSkuId().equals(detail.getSkuId())) {
                        batch = b;
                        break;
                    }
                }
            }

            if (batch == null) {
                // 如果没有找到批次，创建新批次
                batch = new InventoryBatch();
                batch.setWarehouseId(outbound.getWarehouseId());
                batch.setSkuId(detail.getSkuId());
                batch.setTotalQty(detail.getOutQty());
                batch.setAvailableQty(detail.getOutQty());
                batch.setFrozenQty(BigDecimal.ZERO);
                batch.setFdaHold(false);
                inventoryBatchMapper.insert(batch);
            } else {
                // 如果找到批次，增加库存数量
                batch.setTotalQty(batch.getTotalQty().add(detail.getOutQty()));
                batch.setAvailableQty(batch.getAvailableQty().add(detail.getOutQty()));
                inventoryBatchMapper.updateByPrimaryKeySelective(batch);
            }

            // 记录库存历史
            InventoryHistory history = new InventoryHistory();
            history.setBinId(detail.getSkuId());
            history.setBeforeQty(BigDecimal.ZERO);
            history.setAfterQty(detail.getOutQty());
            history.setDiffQty(detail.getOutQty());
            history.setInventoryOpType("OUT_CANCEL");
            history.setRelatedOrderId(outboundId);
            history.setOperationDate(new Date());
            history.setOperatorId(outbound.getCreateBy());
            inventoryHistoryMapper.insert(history);
        }

        // 更新出库单状态为已取消
        outbound.setOutboundStatus("CANCELLED");
        return outboundMapper.updateByPrimaryKeySelective(outbound);
    }

    @Override
    @Transactional
    public List<OutboundPickingTask> generatePickingTask(Long outboundId) {
        Outbound outbound = outboundMapper.selectByPrimaryKey(outboundId);
        if (outbound == null) {
            throw new RuntimeException("出库单不存在");
        }

        if (!"PENDING".equals(outbound.getOutboundStatus())) {
            throw new RuntimeException("出库单状态不正确(需为PENDING)，无法生成拣货任务");
        }

        List<OutboundDetails> details = outboundDetailsMapper.selectByOutboundId(outboundId);
        if (details == null || details.isEmpty()) {
            throw new RuntimeException("出库单没有明细");
        }

        List<OutboundPickingTask> tasks = new ArrayList<>();
        for (OutboundDetails detail : details) {
            BigDecimal neededQty = detail.getOutQty();
            Long skuId = detail.getSkuId();

            // 查找该 SKU 的库存分布
            List<InventoryBin> bins = inventoryBinMapper.selectBySkuId(skuId);
            if (bins == null || bins.isEmpty()) {
                throw new RuntimeException("SKU " + skuId + " 库存不足");
            }

            for (InventoryBin bin : bins) {
                if (neededQty.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }

                if (bin.getTotalQty().compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                InventoryBatch batch = inventoryBatchMapper.selectByPrimaryKey(bin.getBatchId());
                if (batch == null) {
                    continue;
                }

                // 计算该 Bin 可分配的数量
                // 限制: 取 Bin物理数量 和 Batch可用数量 的较小值
                BigDecimal allocatable = neededQty.min(bin.getTotalQty()).min(batch.getAvailableQty());

                if (allocatable.compareTo(BigDecimal.ZERO) > 0) {
                    // 创建拣货任务
                    OutboundPickingTask task = new OutboundPickingTask();
                    task.setId(System.currentTimeMillis() + (long) (Math.random() * 10000));
                    task.setOutboundDetailsId(detail.getId());
                    task.setInventoryBinId(bin.getId());
                    task.setToPickedQty(allocatable);
                    task.setPickedQty(BigDecimal.ZERO);
                    task.setTaskStatus(false);
                    task.setOperationTime(new Date());
                    task.setOperatorId(outbound.getCreateBy());
                    outboundPickingTaskMapper.insert(task);
                    tasks.add(task);

                    // 锁定库存 (扣减 available, 增加 frozen)
                    batch.setAvailableQty(batch.getAvailableQty().subtract(allocatable));
                    batch.setFrozenQty(batch.getFrozenQty().add(allocatable));
                    inventoryBatchMapper.updateByPrimaryKeySelective(batch);

                    neededQty = neededQty.subtract(allocatable);
                }
            }

            if (neededQty.compareTo(BigDecimal.ZERO) > 0) {
                throw new RuntimeException("SKU " + skuId + " 库存不足，缺货数量: " + neededQty);
            }
        }

        // 更新出库单状态为 PICKING
        outbound.setOutboundStatus("PICKING");
        outboundMapper.updateByPrimaryKeySelective(outbound);

        return tasks;
    }

    @Override
    @Transactional
    public int completePickingTask(Long taskId) {
        OutboundPickingTask task = outboundPickingTaskMapper.selectByPrimaryKey(taskId);
        if (task == null || task.getTaskStatus()) {
            return 0;
        }

        OutboundDetails detail = outboundDetailsMapper.selectByPrimaryKey(task.getOutboundDetailsId());
        if (detail == null) {
            return 0;
        }

        Outbound outbound = outboundMapper.selectByPrimaryKey(detail.getOutboundId());
        if (outbound == null) {
            return 0;
        }

        // 使用任务中记录的库位 ID
        InventoryBin bin = null;
        if (task.getInventoryBinId() != null) {
            bin = inventoryBinMapper.selectByPrimaryKey(task.getInventoryBinId());
        }

        // 如果任务中没有记录 Bin ID (旧数据兼容)，尝试查找
        if (bin == null) {
            // 这是一个兜底逻辑，但在新的 generate 逻辑下不应该发生
            throw new RuntimeException("任务关联的库位不存在");
        }

        InventoryBatch batch = inventoryBatchMapper.selectByPrimaryKey(bin.getBatchId());
        if (batch == null) {
            throw new RuntimeException("库存批次不存在");
        }

        // 确认任务完成
        BigDecimal pickedQty = task.getToPickedQty(); // 假设全额拣货
        task.setPickedQty(pickedQty);
        task.setTaskStatus(true);
        outboundPickingTaskMapper.updateByPrimaryKeySelective(task);

        // 更新库存批次: 扣减 frozenQty 和 totalQty (因为 generate 时已经扣了 available 增加了 frozen)
        batch.setFrozenQty(batch.getFrozenQty().subtract(pickedQty));
        batch.setTotalQty(batch.getTotalQty().subtract(pickedQty));

        if (batch.getTotalQty().compareTo(BigDecimal.ZERO) <= 0) {
            inventoryBatchMapper.deleteByPrimaryKey(batch.getId());
            inventoryBinMapper.deleteByPrimaryKey(bin.getId());
        } else {
            inventoryBatchMapper.updateByPrimaryKeySelective(batch);

            // 更新库位库存
            bin.setTotalQty(bin.getTotalQty().subtract(pickedQty));
            if (bin.getTotalQty().compareTo(BigDecimal.ZERO) <= 0) {
                inventoryBinMapper.deleteByPrimaryKey(bin.getId());
            } else {
                inventoryBinMapper.updateByPrimaryKeySelective(bin);
            }
        }

        PickingRecord record = new PickingRecord();
        record.setPickingTaskId(task.getId());
        record.setOutboundId(outbound.getId());
        record.setOutboundDetailId(detail.getId());
        record.setSkuId(detail.getSkuId());
        record.setPickQty(pickedQty);
        record.setActualQty(pickedQty);
        record.setWarehouseId(outbound.getWarehouseId());
        record.setBinId(bin.getId());
        record.setPicker(outbound.getCreateBy() != null ? outbound.getCreateBy().toString() : "SYSTEM");
        record.setPickTime(new Date());
        record.setStatus("COMPLETED");
        if (batch != null) {
            record.setBatchNo(batch.getBatchNo());
        }
        pickingRecordService.insert(record);

        InventoryHistory history = new InventoryHistory();
        history.setBinId(detail.getSkuId());
        history.setBeforeQty(pickedQty);
        history.setAfterQty(BigDecimal.ZERO);
        history.setDiffQty(pickedQty.negate());
        history.setInventoryOpType("OUT_PICK");
        history.setRelatedOrderId(outbound.getId());
        history.setOperationDate(new Date());
        history.setOperatorId(outbound.getCreateBy());
        inventoryHistoryMapper.insert(history);

        return 1;
    }

    @Override
    public List<OutboundVO> selectAllWithDetails() {
        return outboundMapper.selectAllWithDetails();
    }
}
