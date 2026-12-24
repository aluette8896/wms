package org.example.wms.vo;

public class ProdTagVO {
    private String id;

    private String tagName;

    private Boolean enableInventoryWarning;

    private String productId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public Boolean getEnableInventoryWarning() {
        return enableInventoryWarning;
    }

    public void setEnableInventoryWarning(Boolean enableInventoryWarning) {
        this.enableInventoryWarning = enableInventoryWarning;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }
}
