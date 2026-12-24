package org.example.wms.entity;

import java.math.BigDecimal;
import java.util.Date;

public class ProdSku {
    private Long id;

    private String skuCode;

    private String prodNameEng;

    private String prodNameChn;

    private Long categoryId;

    private Long secondCategoryId;

    private Long firstCategoryId;

    private String imageUrl;

    private String outerImageUrl;

    private String innerImageUrl;

    private Boolean isEnabled;

    private String saleStorageUnit;

    private String storageUnit;

    private BigDecimal conversionStorageToSaleUnit;

    private BigDecimal palletStorageCapacity;

    private BigDecimal cost;

    private BigDecimal weight;

    private BigDecimal volume;

    private String prodType;

    private Long storageTypeId;

    private String origin;

    private String remark;

    private Date createTime;

    private String createBy;

    private String updateBy;

    private Date updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode == null ? null : skuCode.trim();
    }

    public String getProdNameEng() {
        return prodNameEng;
    }

    public void setProdNameEng(String prodNameEng) {
        this.prodNameEng = prodNameEng == null ? null : prodNameEng.trim();
    }

    public String getProdNameChn() {
        return prodNameChn;
    }

    public void setProdNameChn(String prodNameChn) {
        this.prodNameChn = prodNameChn == null ? null : prodNameChn.trim();
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getSecondCategoryId() {
        return secondCategoryId;
    }

    public void setSecondCategoryId(Long secondCategoryId) {
        this.secondCategoryId = secondCategoryId;
    }

    public Long getFirstCategoryId() {
        return firstCategoryId;
    }

    public void setFirstCategoryId(Long firstCategoryId) {
        this.firstCategoryId = firstCategoryId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl == null ? null : imageUrl.trim();
    }

    public String getOuterImageUrl() {
        return outerImageUrl;
    }

    public void setOuterImageUrl(String outerImageUrl) {
        this.outerImageUrl = outerImageUrl == null ? null : outerImageUrl.trim();
    }

    public String getInnerImageUrl() {
        return innerImageUrl;
    }

    public void setInnerImageUrl(String innerImageUrl) {
        this.innerImageUrl = innerImageUrl == null ? null : innerImageUrl.trim();
    }

    public Boolean getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Boolean isEnabled) {
        this.isEnabled = isEnabled;
    }

    public String getSaleStorageUnit() {
        return saleStorageUnit;
    }

    public void setSaleStorageUnit(String saleStorageUnit) {
        this.saleStorageUnit = saleStorageUnit == null ? null : saleStorageUnit.trim();
    }

    public String getStorageUnit() {
        return storageUnit;
    }

    public void setStorageUnit(String storageUnit) {
        this.storageUnit = storageUnit == null ? null : storageUnit.trim();
    }

    public BigDecimal getConversionStorageToSaleUnit() {
        return conversionStorageToSaleUnit;
    }

    public void setConversionStorageToSaleUnit(BigDecimal conversionStorageToSaleUnit) {
        this.conversionStorageToSaleUnit = conversionStorageToSaleUnit;
    }

    public BigDecimal getPalletStorageCapacity() {
        return palletStorageCapacity;
    }

    public void setPalletStorageCapacity(BigDecimal palletStorageCapacity) {
        this.palletStorageCapacity = palletStorageCapacity;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public BigDecimal getVolume() {
        return volume;
    }

    public void setVolume(BigDecimal volume) {
        this.volume = volume;
    }

    public String getProdType() {
        return prodType;
    }

    public void setProdType(String prodType) {
        this.prodType = prodType == null ? null : prodType.trim();
    }

    public Long getStorageTypeId() {
        return storageTypeId;
    }

    public void setStorageTypeId(Long storageTypeId) {
        this.storageTypeId = storageTypeId;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin == null ? null : origin.trim();
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark == null ? null : remark.trim();
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy == null ? null : createBy.trim();
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy == null ? null : updateBy.trim();
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}