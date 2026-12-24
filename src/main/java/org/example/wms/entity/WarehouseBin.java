package org.example.wms.entity;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

public class WarehouseBin {
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    private String binName;

    private Long warehouseId;

    private Long zoneId;

    private Integer onZoomLevel;

    private String rackType;

    private String binType;

    private BigDecimal maximumCapcity;

    private String capcityUnit;

    private BigDecimal maximumVolume;

    private String volumeUnit;

    private String storageRule;

    private Boolean isEnabled;

    private BigDecimal lowStorageAlertRato;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBinName() {
        return binName;
    }

    public void setBinName(String binName) {
        this.binName = binName == null ? null : binName.trim();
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

    public Integer getOnZoomLevel() {
        return onZoomLevel;
    }

    public void setOnZoomLevel(Integer onZoomLevel) {
        this.onZoomLevel = onZoomLevel;
    }

    public String getRackType() {
        return rackType;
    }

    public void setRackType(String rackType) {
        this.rackType = rackType == null ? null : rackType.trim();
    }

    public String getBinType() {
        return binType;
    }

    public void setBinType(String binType) {
        this.binType = binType == null ? null : binType.trim();
    }

    public BigDecimal getMaximumCapcity() {
        return maximumCapcity;
    }

    public void setMaximumCapcity(BigDecimal maximumCapcity) {
        this.maximumCapcity = maximumCapcity;
    }

    public String getCapcityUnit() {
        return capcityUnit;
    }

    public void setCapcityUnit(String capcityUnit) {
        this.capcityUnit = capcityUnit == null ? null : capcityUnit.trim();
    }

    public BigDecimal getMaximumVolume() {
        return maximumVolume;
    }

    public void setMaximumVolume(BigDecimal maximumVolume) {
        this.maximumVolume = maximumVolume;
    }

    public String getVolumeUnit() {
        return volumeUnit;
    }

    public void setVolumeUnit(String volumeUnit) {
        this.volumeUnit = volumeUnit == null ? null : volumeUnit.trim();
    }

    public String getStorageRule() {
        return storageRule;
    }

    public void setStorageRule(String storageRule) {
        this.storageRule = storageRule == null ? null : storageRule.trim();
    }

    public Boolean getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Boolean isEnabled) {
        this.isEnabled = isEnabled;
    }

    public BigDecimal getLowStorageAlertRato() {
        return lowStorageAlertRato;
    }

    public void setLowStorageAlertRato(BigDecimal lowStorageAlertRato) {
        this.lowStorageAlertRato = lowStorageAlertRato;
    }
}