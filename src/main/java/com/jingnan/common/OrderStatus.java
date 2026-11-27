package com.jingnan.common;

/**
 * 订单状态：新订单等待付款，未付款订单可以取消。
 */
public enum OrderStatus {

    PENDING_PAYMENT("待付款", "pending"),
    CANCELLED("已取消", "cancelled");

    private final String label;
    private final String css;

    OrderStatus(String label, String css) {
        this.label = label;
        this.css = css;
    }

    public String getLabel() {
        return label;
    }

    public String getCss() {
        return css;
    }
}
