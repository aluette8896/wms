package org.example.wms.entity;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

public class WarehouseRack {
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    private String rackName;

    private Long warehouseId;

    private Long zoneId;

    private BigDecimal length;

    private BigDecimal width;

    private String rackType;

    private Boolean isDouble;

    private String positionInDouble;

    private Long relatedRack;

    private Boolean isEnabled;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRackName() {
        return rackName;
    }

    public void setRackName(String rackName) {
        this.rackName = rackName == null ? null : rackName.trim();
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public Long getZoneId() {
        return zoneId;
    }

    public void setZoneId(Long zoneId) {
        this.zoneId = zoneId;
    }

    public BigDecimal getLength() {
        return length;
    }

    public void setLength(BigDecimal length) {
        this.length = length;
    }

    public BigDecimal getWidth() {
        return width;
    }

    public void setWidth(BigDecimal width) {
        this.width = width;
    }

    public String getRackType() {
        return rackType;
    }

    public void setRackType(String rackType) {
        this.rackType = rackType == null ? null : rackType.trim();
    }

    public Boolean getIsDouble() {
        return isDouble;
    }

    public void setIsDouble(Boolean isDouble) {
        this.isDouble = isDouble;
    }

    public String getPositionInDouble() {
        return positionInDouble;
    }

    public void setPositionInDouble(String positionInDouble) {
        this.positionInDouble = positionInDouble == null ? null : positionInDouble.trim();
    }

    public Long getRelatedRack() {
        return relatedRack;
    }

    public void setRelatedRack(Long relatedRack) {
        this.relatedRack = relatedRack;
    }

    public Boolean getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Boolean isEnabled) {
        this.isEnabled = isEnabled;
    }
}