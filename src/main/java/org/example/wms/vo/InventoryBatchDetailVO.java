package org.example.wms.vo;

import java.math.BigDecimal;
import java.util.List;

public class InventoryBatchDetailVO {
    private Long batchId;
    private String batchNo;
    private Long warehouseId;
    private String warehouseName;
    private BigDecimal totalQty;
    private BigDecimal availableQty;
    private BigDecimal frozenQty;
    private List<InventoryBinDetailVO> bins;

    public Long getBatchId() {
        return batchId;
    }

    public void setBatchId(Long batchId) {
        this.batchId = batchId;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public BigDecimal getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(BigDecimal totalQty) {
        this.totalQty = totalQty;
    }

    public BigDecimal getAvailableQty() {
        return availableQty;
    }

    public void setAvailableQty(BigDecimal availableQty) {
        this.availableQty = availableQty;
    }

    public BigDecimal getFrozenQty() {
        return frozenQty;
    }

    public void setFrozenQty(BigDecimal frozenQty) {
        this.frozenQty = frozenQty;
    }

    public List<InventoryBinDetailVO> getBins() {
        return bins;
    }

    public void setBins(List<InventoryBinDetailVO> bins) {
        this.bins = bins;
    }
}