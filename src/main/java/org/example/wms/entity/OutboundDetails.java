package org.example.wms.entity;

import java.math.BigDecimal;

public class OutboundDetails {
    private Long id;

    private Long outboundId;

    private Long skuId;

    private BigDecimal outQty;

    private String qtyUnit;

    private BigDecimal outWeight;

    private BigDecimal nonStandardWeight;

    private String weightUnit;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOutboundId() {
        return outboundId;
    }

    public void setOutboundId(Long outboundId) {
        this.outboundId = outboundId;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public BigDecimal getOutQty() {
        return outQty;
    }

    public void setOutQty(BigDecimal outQty) {
        this.outQty = outQty;
    }

    public String getQtyUnit() {
        return qtyUnit;
    }

    public void setQtyUnit(String qtyUnit) {
        this.qtyUnit = qtyUnit == null ? null : qtyUnit.trim();
    }

    public BigDecimal getOutWeight() {
        return outWeight;
    }

    public void setOutWeight(BigDecimal outWeight) {
        this.outWeight = outWeight;
    }

    public BigDecimal getNonStandardWeight() {
        return nonStandardWeight;
    }

    public void setNonStandardWeight(BigDecimal nonStandardWeight) {
        this.nonStandardWeight = nonStandardWeight;
    }

    public String getWeightUnit() {
        return weightUnit;
    }

    public void setWeightUnit(String weightUnit) {
        this.weightUnit = weightUnit == null ? null : weightUnit.trim();
    }
}