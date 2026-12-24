package org.example.wms.vo;

import java.math.BigDecimal;
import java.util.List;

public class InventoryDetailVO {
    private Long skuId;
    private String sku;
    private String productNameEn;
    private String productNameZh;
    private BigDecimal totalQty;
    private BigDecimal availableQty;
    private BigDecimal frozenQty;
    private List<InventoryBatchDetailVO> batches;

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getProductNameEn() {
        return productNameEn;
    }

    public void setProductNameEn(String productNameEn) {
        this.productNameEn = productNameEn;
    }

    public String getProductNameZh() {
        return productNameZh;
    }

    public void setProductNameZh(String productNameZh) {
        this.productNameZh = productNameZh;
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

    public List<InventoryBatchDetailVO> getBatches() {
        return batches;
    }

    public void setBatches(List<InventoryBatchDetailVO> batches) {
        this.batches = batches;
    }
}