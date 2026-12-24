package org.example.wms.service.impl;

import org.example.wms.entity.InboundReceivingTask;
import org.example.wms.entity.OutboundPickingTask;
import org.example.wms.mapper.WarehouseMapper;
import org.example.wms.mapper.ProdSkuMapper;
import org.example.wms.mapper.InventoryBatchMapper;
import org.example.wms.mapper.InboundMapper;
import org.example.wms.mapper.OutboundMapper;
import org.example.wms.mapper.InboundReceivingTaskMapper;
import org.example.wms.mapper.OutboundPickingTaskMapper;
import org.example.wms.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private ProdSkuMapper prodSkuMapper;

    @Autowired
    private InventoryBatchMapper inventoryBatchMapper;

    @Autowired
    private InboundMapper inboundMapper;

    @Autowired
    private OutboundMapper outboundMapper;

    @Autowired
    private InboundReceivingTaskMapper inboundReceivingTaskMapper;

    @Autowired
    private OutboundPickingTaskMapper outboundPickingTaskMapper;

    @Override
    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        // 基础统计信息
        List<?> warehouses = warehouseMapper.selectAll();
        statistics.put("warehouseCount", warehouses != null ? warehouses.size() : 0);

        List<?> products = prodSkuMapper.selectAll();
        statistics.put("productCount", products != null ? products.size() : 0);

        List<?> inventoryBatches = inventoryBatchMapper.selectAll();
        BigDecimal totalInventory = BigDecimal.ZERO;
        BigDecimal availableInventory = BigDecimal.ZERO;
        BigDecimal frozenInventory = BigDecimal.ZERO;
        int fdaHoldCount = 0;
        int lowStockCount = 0;

        if (inventoryBatches != null) {
            for (Object batch : inventoryBatches) {
                if (batch instanceof org.example.wms.entity.InventoryBatch) {
                    org.example.wms.entity.InventoryBatch ib = (org.example.wms.entity.InventoryBatch) batch;
                    if (ib.getTotalQty() != null) {
                        totalInventory = totalInventory.add(ib.getTotalQty());
                    }
                    if (ib.getAvailableQty() != null) {
                        availableInventory = availableInventory.add(ib.getAvailableQty());
                    }
                    if (ib.getFrozenQty() != null) {
                        frozenInventory = frozenInventory.add(ib.getFrozenQty());
                    }
                    if (ib.getFdaHold() != null && ib.getFdaHold()) {
                        fdaHoldCount++;
                    }
                    // 假设库存数量小于10为低库存
                    if (ib.getAvailableQty() != null && ib.getAvailableQty().compareTo(new BigDecimal(10)) < 0) {
                        lowStockCount++;
                    }
                }
            }
        }
        statistics.put("totalInventory", totalInventory);
        statistics.put("availableInventory", availableInventory);
        statistics.put("frozenInventory", frozenInventory);
        statistics.put("fdaHoldCount", fdaHoldCount);
        statistics.put("lowStockCount", lowStockCount);

        // 订单数量统计
        List<?> inbounds = inboundMapper.selectAll();
        statistics.put("inboundCount", inbounds != null ? inbounds.size() : 0);

        List<?> outbounds = outboundMapper.selectAll();
        statistics.put("outboundCount", outbounds != null ? outbounds.size() : 0);

        // 待处理任务数量
        // 0 / PENDING
        List<?> pendingReceivingTasks = inboundReceivingTaskMapper.selectByCondition(new InboundReceivingTask() {
            {
                setTaskStatus((byte) 0);
            }
        });
        statistics.put("pendingReceivingTasks", pendingReceivingTasks != null ? pendingReceivingTasks.size() : 0);

        List<?> pendingPickingTasks = outboundPickingTaskMapper.selectByCondition(new OutboundPickingTask() {
            {
                setTaskStatus(false);
            }
        });
        statistics.put("pendingPickingTasks", pendingPickingTasks != null ? pendingPickingTasks.size() : 0);

        // 库存状态分布
        Map<String, Object> inventoryStatusDistribution = new HashMap<>();
        inventoryStatusDistribution.put("available", availableInventory);
        inventoryStatusDistribution.put("frozen", frozenInventory);
        inventoryStatusDistribution.put("fdaHold", fdaHoldCount);
        statistics.put("inventoryStatusDistribution", inventoryStatusDistribution);

        // 近期入库/出库趋势（简单模拟，按天统计最近7天）
        Map<String, Map<String, Integer>> recentTrends = new HashMap<>();
        // 这里可以根据需要实现更复杂的趋势统计，目前用模拟数据
        Map<String, Integer> inboundTrend = new HashMap<>();
        Map<String, Integer> outboundTrend = new HashMap<>();

        for (int i = 6; i >= 0; i--) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, -i);
            String date = new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
            inboundTrend.put(date, (int) (Math.random() * 10) + 1);
            outboundTrend.put(date, (int) (Math.random() * 15) + 1);
        }

        recentTrends.put("inbound", inboundTrend);
        recentTrends.put("outbound", outboundTrend);
        statistics.put("recentTrends", recentTrends);

        return statistics;
    }
}
