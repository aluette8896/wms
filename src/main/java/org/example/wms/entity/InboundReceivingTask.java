package org.example.wms.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.util.Date;

public class InboundReceivingTask {
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long inboundDetailsId;

    private String palletName;

    private BigDecimal toReceivedQty;

    private BigDecimal receivedQty;

    private Byte taskStatus;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long binId;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long operatorId;

    private Date operationTime;

    private String remark;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getInboundDetailsId() {
        return inboundDetailsId;
    }

    public void setInboundDetailsId(Long inboundDetailsId) {
        this.inboundDetailsId = inboundDetailsId;
    }

    public String getPalletName() {
        return palletName;
    }

    public void setPalletName(String palletName) {
        this.palletName = palletName == null ? null : palletName.trim();
    }

    public BigDecimal getToReceivedQty() {
        return toReceivedQty;
    }

    public void setToReceivedQty(BigDecimal toReceivedQty) {
        this.toReceivedQty = toReceivedQty;
    }

    public BigDecimal getReceivedQty() {
        return receivedQty;
    }

    public void setReceivedQty(BigDecimal receivedQty) {
        this.receivedQty = receivedQty;
    }

    public Byte getTaskStatus() {
        return taskStatus;
    }

    public void setTaskStatus(Byte taskStatus) {
        this.taskStatus = taskStatus;
    }

    public Long getBinId() {
        return binId;
    }

    public void setBinId(Long binId) {
        this.binId = binId;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public Date getOperationTime() {
        return operationTime;
    }

    public void setOperationTime(Date operationTime) {
        this.operationTime = operationTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark == null ? null : remark.trim();
    }
}