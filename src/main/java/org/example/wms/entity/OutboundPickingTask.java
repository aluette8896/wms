package org.example.wms.entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.math.BigDecimal;
import java.util.Date;

public class OutboundPickingTask {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long outboundDetailsId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long inventoryBinId;

    private String palletName;

    private Boolean taskStatus;

    private BigDecimal toPickedQty;

    private BigDecimal pickedQty;

    private String qtyUnit;

    private Date operationTime;

    private Long operatorId;

    private String remark;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOutboundDetailsId() {
        return outboundDetailsId;
    }

    public void setOutboundDetailsId(Long outboundDetailsId) {
        this.outboundDetailsId = outboundDetailsId;
    }

    public Long getInventoryBinId() {
        return inventoryBinId;
    }

    public void setInventoryBinId(Long inventoryBinId) {
        this.inventoryBinId = inventoryBinId;
    }

    public String getPalletName() {
        return palletName;
    }

    public void setPalletName(String palletName) {
        this.palletName = palletName == null ? null : palletName.trim();
    }

    public Boolean getTaskStatus() {
        return taskStatus;
    }

    public void setTaskStatus(Boolean taskStatus) {
        this.taskStatus = taskStatus;
    }

    public BigDecimal getToPickedQty() {
        return toPickedQty;
    }

    public void setToPickedQty(BigDecimal toPickedQty) {
        this.toPickedQty = toPickedQty;
    }

    public BigDecimal getPickedQty() {
        return pickedQty;
    }

    public void setPickedQty(BigDecimal pickedQty) {
        this.pickedQty = pickedQty;
    }

    public String getQtyUnit() {
        return qtyUnit;
    }

    public void setQtyUnit(String qtyUnit) {
        this.qtyUnit = qtyUnit == null ? null : qtyUnit.trim();
    }

    public Date getOperationTime() {
        return operationTime;
    }

    public void setOperationTime(Date operationTime) {
        this.operationTime = operationTime;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark == null ? null : remark.trim();
    }
}