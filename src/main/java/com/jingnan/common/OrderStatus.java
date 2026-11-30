package com.jingnan.common;

/**
 * 订单状态：新订单等待付款，付款后等待发货，发货后等待收货，收货完成或未付款取消。
 */
public enum OrderStatus {

    PENDING_PAYMENT("待付款", "pending"),
    PAID("待发货", "paid"),
    SHIPPED("已发货", "shipped"),
    COMPLETED("已完成", "completed"),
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
