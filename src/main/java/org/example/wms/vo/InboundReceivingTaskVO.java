package org.example.wms.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.util.Date;

public class InboundReceivingTaskVO {
  @JsonFormat(shape = JsonFormat.Shape.STRING)
  private Long id;

  private String inboundOrderNo;
  private String warehouseName;
  private String productName;
  private String skuCode;
  private String receivingMethod; // 托盘/箱/件

  private BigDecimal actualQuantity; // received_qty
  private BigDecimal plannedQuantity; // to_received_qty
  private BigDecimal totalWeight;

  private String status; // task_status

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getInboundOrderNo() {
    return inboundOrderNo;
  }

  public void setInboundOrderNo(String inboundOrderNo) {
    this.inboundOrderNo = inboundOrderNo;
  }

  public String getWarehouseName() {
    return warehouseName;
  }

  public void setWarehouseName(String warehouseName) {
    this.warehouseName = warehouseName;
  }

  public String getProductName() {
    return productName;
  }

  public void setProductName(String productName) {
    this.productName = productName;
  }

  public String getSkuCode() {
    return skuCode;
  }

  public void setSkuCode(String skuCode) {
    this.skuCode = skuCode;
  }

  public String getReceivingMethod() {
    return receivingMethod;
  }

  public void setReceivingMethod(String receivingMethod) {
    this.receivingMethod = receivingMethod;
  }

  public BigDecimal getActualQuantity() {
    return actualQuantity;
  }

  public void setActualQuantity(BigDecimal actualQuantity) {
    this.actualQuantity = actualQuantity;
  }

  public BigDecimal getPlannedQuantity() {
    return plannedQuantity;
  }

  public void setPlannedQuantity(BigDecimal plannedQuantity) {
    this.plannedQuantity = plannedQuantity;
  }

  public BigDecimal getTotalWeight() {
    return totalWeight;
  }

  public void setTotalWeight(BigDecimal totalWeight) {
    this.totalWeight = totalWeight;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }
}
