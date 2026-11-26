package com.jingnan.common;

/**
 * 商品上架状态。
 */
public enum ProductStatus {
    ON_SALE("在售"),
    OFF_SHELF("已下架");

    private final String label;

    ProductStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}


