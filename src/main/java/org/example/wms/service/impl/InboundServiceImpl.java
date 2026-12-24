package org.example.wms.service.impl;

import org.example.wms.dto.InboundDTO;
import org.example.wms.dto.InboundDetailDTO;
import org.example.wms.entity.*;
import org.example.wms.mapper.*;
import org.example.wms.service.InboundService;
import org.example.wms.service.ReceivingRecordService;
import org.example.wms.vo.InboundVO;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

@Service
public class InboundServiceImpl implements InboundService {

    @Autowired
    private InboundMapper inboundMapper;

    @Autowired
    private InboundDetailsMapper inboundDetailsMapper;

    @Autowired
    private InboundReceivingTaskMapper inboundReceivingTaskMapper;

    @Autowired
    private InventoryBatchMapper inventoryBatchMapper;

    @Autowired
    private InventoryBinMapper inventoryBinMapper;

    @Autowired
    private InventoryHistoryMapper inventoryHistoryMapper;

    @Autowired
    private ReceivingRecordService receivingRecordService;

    @Autowired
    private ProdSkuMapper prodSkuMapper;

    @Override
    public Inbound getById(Long id) {
        return inboundMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Inbound> getAll() {
        return inboundMapper.selectAll();
    }

    @Override
    public PageResult<Inbound> getPage(Inbound condition, PageRequest pageRequest) {
        List<Inbound> list = inboundMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    @Transactional
    public int insert(InboundDTO inboundDTO) {
        // 验证入库单中包含的产品不能为空
        if (inboundDTO.getDetails() == null || inboundDTO.getDetails().isEmpty()) {
            throw new RuntimeException("入库单中包含的产品不能为空");
        }

        // 验证附件不能为空
        if (inboundDTO.getAttachmentUrls() == null || inboundDTO.getAttachmentUrls().trim().isEmpty()) {
            throw new RuntimeException("入库单必须上传附件");
        }

        Inbound inbound = new Inbound();
        BeanUtils.copyProperties(inboundDTO, inbound);

        // 生成唯一入库单号: IN+日期+流水号
        String prefix = "IN" + new java.text.SimpleDateFormat("yyyyMMdd").format(new Date());
        String maxInboundNo = inboundMapper.selectMaxInboundNoByPrefix(prefix);
        String sequence = "0001";
        if (maxInboundNo != null && maxInboundNo.length() > 10) {
            String currentSeq = maxInboundNo.substring(10);
            sequence = String.format("%04d", Integer.parseInt(currentSeq) + 1);
        }
        String inboundNo = prefix + sequence;
        inbound.setInboundNo(inboundNo);

        // 生成唯一ID
        inbound.setId(System.currentTimeMillis() + (long) (Math.random() * 1000));

        inbound.setCreateTime(new Date());
        inbound.setInboundStatus("0"); // 0: 待入库
        inboundMapper.insert(inbound);

        // 处理入库单详情
        for (InboundDetailDTO detailDTO : inboundDTO.getDetails()) {
            InboundDetails detail = new InboundDetails();
            BeanUtils.copyProperties(detailDTO, detail);
            detail.setInboundId(inbound.getId());
            // 生成唯一ID
            detail.setId(System.currentTimeMillis() + (long) (Math.random() * 1000));
            // 设置默认值
            if (detail.getReceivedQty() == null) {
                detail.setReceivedQty(BigDecimal.ZERO);
            }
            inboundDetailsMapper.insert(detail);
        }

        return 1;
    }

    @Override
    public int update(Inbound record) {
        return inboundMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return inboundMapper.deleteByPrimaryKey(id);
    }

    @Override
    @Transactional
    public int confirmInbound(Long inboundId) {
        Inbound inbound = inboundMapper.selectByPrimaryKey(inboundId);
        if (inbound == null || !"0".equals(inbound.getInboundStatus())) {
            return 0;
        }

        inbound.setInboundStatus("2"); // 2: 已完成
        inboundMapper.updateByPrimaryKeySelective(inbound);

        List<InboundDetails> details = inboundDetailsMapper.selectByInboundId(inboundId);
        for (InboundDetails detail : details) {
            InventoryBatch batch = inventoryBatchMapper.selectByWarehouseAndSkuAndBatch(
                    inbound.getWarehouseId(), detail.getSkuId(), detail.getBatchNo());
            if (batch == null) {
                batch = new InventoryBatch();
                batch.setWarehouseId(inbound.getWarehouseId());
                batch.setSkuId(detail.getSkuId());
                batch.setBatchNo(detail.getBatchNo());
                batch.setTotalQty(detail.getToReceivedQty());
                batch.setAvailableQty(detail.getToReceivedQty());
                inventoryBatchMapper.insert(batch);
            } else {
                batch.setTotalQty(batch.getTotalQty().add(detail.getToReceivedQty()));
                batch.setAvailableQty(batch.getAvailableQty().add(detail.getToReceivedQty()));
                inventoryBatchMapper.updateByPrimaryKeySelective(batch);
            }

            InventoryHistory history = new InventoryHistory();
            history.setBinId(detail.getSkuId());
            history.setBeforeQty(BigDecimal.ZERO);
            history.setAfterQty(detail.getToReceivedQty());
            history.setDiffQty(detail.getToReceivedQty());
            history.setInventoryOpType("INBOUND");
            history.setRelatedOrderId(inboundId);
            history.setOperationDate(new Date());
            history.setOperatorId(inbound.getCreateBy());
            inventoryHistoryMapper.insert(history);
        }

        return 1;
    }

    @Override
    public int cancelInbound(Long inboundId) {
        Inbound inbound = inboundMapper.selectByPrimaryKey(inboundId);
        if (inbound == null || !"0".equals(inbound.getInboundStatus())) {
            return 0;
        }

        inbound.setInboundStatus("3"); // 3: 已作废
        return inboundMapper.updateByPrimaryKeySelective(inbound);
    }

    @Override
    @Transactional
    public List<InboundReceivingTask> generateReceivingTask(Long inboundId) {
        Inbound inbound = inboundMapper.selectByPrimaryKey(inboundId);
        if (inbound == null || !"0".equals(inbound.getInboundStatus())) {
            return List.of();
        }

        List<InboundDetails> details = inboundDetailsMapper.selectByInboundId(inboundId);
        if (details == null || details.isEmpty()) {
            return List.of();
        }

        List<InboundReceivingTask> tasks = new ArrayList<>();
        for (InboundDetails detail : details) {
            InboundReceivingTask task = new InboundReceivingTask();
            // 生成唯一ID
            task.setId(System.currentTimeMillis() + (long) (Math.random() * 1000));
            task.setInboundDetailsId(detail.getId());
            task.setToReceivedQty(detail.getToReceivedQty());
            task.setReceivedQty(BigDecimal.ZERO);
            task.setTaskStatus((byte) 0); // 0表示待收货 -> PENDING
            task.setOperationTime(new Date());
            inboundReceivingTaskMapper.insert(task);
            tasks.add(task);
        }

        return tasks;
    }

    @Override
    @Transactional
    public int completeReceivingTask(org.example.wms.dto.CompleteTaskDTO dto) {
        Long taskId = dto.getTaskId();
        Long binId = dto.getBinId();
        List<org.example.wms.dto.CompleteTaskDTO.TrayInfoDTO> trays = dto.getTrays();

        InboundReceivingTask task = inboundReceivingTaskMapper.selectByPrimaryKey(taskId);
        if (task == null || task.getTaskStatus() != 0) {
            return 0;
        }

        InboundDetails detail = inboundDetailsMapper.selectByPrimaryKey(task.getInboundDetailsId());
        if (detail == null) {
            return 0;
        }

        Inbound inbound = inboundMapper.selectByPrimaryKey(detail.getInboundId());
        if (inbound == null) {
            return 0;
        }

        // If no trays provided, use default logic (receive full quantity as one pallet)
        if (trays == null || trays.isEmpty()) {
            return processTaskCompletion(task, detail, inbound, binId, detail.getToReceivedQty(), null);
        }

        // Handle multiple trays (splitting the task)
        int successCount = 0;
        for (int i = 0; i < trays.size(); i++) {
            org.example.wms.dto.CompleteTaskDTO.TrayInfoDTO tray = trays.get(i);
            InboundReceivingTask currentTask;

            if (i == 0) {
                // Reuse the existing task for the first tray
                currentTask = task;
            } else {
                // Create new tasks for subsequent trays
                currentTask = new InboundReceivingTask();
                currentTask.setId(System.currentTimeMillis() + (long) (Math.random() * 1000) + i);
                currentTask.setInboundDetailsId(detail.getId());
                currentTask.setTaskStatus((byte) 0);
                currentTask.setOperationTime(new Date());
                inboundReceivingTaskMapper.insert(currentTask);
            }

            currentTask.setPalletName(tray.getTrayNo());
            currentTask.setToReceivedQty(tray.getQuantity()); // Update plan qty to match split

            processTaskCompletion(currentTask, detail, inbound, binId, tray.getQuantity(), tray.getProductionDate());
            successCount++;
        }

        return successCount;
    }

    private int processTaskCompletion(InboundReceivingTask task, InboundDetails detail, Inbound inbound, Long binId,
            BigDecimal qty, Date productionDate) {
        // 设置任务的库位和状态
        task.setBinId(binId);
        task.setReceivedQty(qty);
        task.setTaskStatus((byte) 1); // 1表示已完成 -> COMPLETED
        inboundReceivingTaskMapper.updateByPrimaryKeySelective(task);

        // 更新库存批次
        InventoryBatch batch = inventoryBatchMapper.selectByWarehouseAndSkuAndBatch(
                inbound.getWarehouseId(), detail.getSkuId(), detail.getBatchNo());
        if (batch == null) {
            batch = new InventoryBatch();
            batch.setWarehouseId(inbound.getWarehouseId());
            batch.setSkuId(detail.getSkuId());
            batch.setBatchNo(detail.getBatchNo());
            batch.setTotalQty(qty);
            batch.setAvailableQty(qty);
            batch.setFrozenQty(BigDecimal.ZERO);
            batch.setFdaHold(false);
            inventoryBatchMapper.insert(batch);
        } else {
            batch.setTotalQty(batch.getTotalQty().add(qty));
            batch.setAvailableQty(batch.getAvailableQty().add(qty));
            inventoryBatchMapper.updateByPrimaryKeySelective(batch);
        }

        // 更新库存库位
        if (binId != null) {
            InventoryBin bin = inventoryBinMapper.selectByBinIdAndBatchId(
                    binId.toString(), batch.getId());
            if (bin == null) {
                bin = new InventoryBin();
                bin.setBinId(binId.toString());
                bin.setBatchId(batch.getId());
                bin.setProductStatus("AVAILABLE");
                bin.setTotalQty(qty);
                inventoryBinMapper.insert(bin);
            } else {
                bin.setTotalQty(bin.getTotalQty().add(qty));
                inventoryBinMapper.updateByPrimaryKeySelective(bin);
            }
        }

        // 记录收货记录
        ReceivingRecord record = new ReceivingRecord();
        record.setReceivingTaskId(task.getId());
        record.setInboundId(inbound.getId());
        record.setInboundDetailId(detail.getId());
        record.setSkuId(detail.getSkuId());
        record.setReceiveQty(qty);
        record.setActualQty(qty);
        record.setWarehouseId(inbound.getWarehouseId());
        record.setBinId(binId);
        record.setBatchNo(detail.getBatchNo());
        record.setReceiver(inbound.getCreateBy() != null ? inbound.getCreateBy().toString() : "SYSTEM");
        record.setReceiveTime(new Date());
        record.setStatus("COMPLETED");
        receivingRecordService.insert(record);

        // 记录库存历史
        InventoryHistory history = new InventoryHistory();
        history.setBinId(detail.getSkuId()); // Note: using SKU ID as bin ID placeholder? logic copied from original
        history.setBeforeQty(BigDecimal.ZERO);
        history.setAfterQty(qty);
        history.setDiffQty(qty);
        history.setInventoryOpType("INBOUND");
        history.setRelatedOrderId(inbound.getId());
        history.setOperationDate(new Date());
        history.setOperatorId(inbound.getCreateBy());
        inventoryHistoryMapper.insert(history);

        return 1;
    }

    @Override
    @Transactional
    public int cancelReceivingTask(Long taskId) {
        InboundReceivingTask task = inboundReceivingTaskMapper.selectByPrimaryKey(taskId);
        if (task == null || task.getTaskStatus() == 1 || task.getTaskStatus() == 2) {
            // 已完成(1)或已取消(2)的任务不能再取消
            return 0;
        }

        // 更新任务状态为已作废
        task.setTaskStatus((byte) 2); // 2表示已作废 -> CANCELLED
        return inboundReceivingTaskMapper.updateByPrimaryKeySelective(task);
    }

    @Override
    public List<InboundVO> selectAllWithDetails() {
        return inboundMapper.selectAllWithDetails();
    }
}
