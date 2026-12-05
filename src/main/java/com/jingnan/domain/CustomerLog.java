package com.jingnan.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 客户行为日志：记录顾客浏览商品与完成购买两类行为，供后台客户管理追溯。
 */
public class CustomerLog {

    public static final String TYPE_BROWSE = "BROWSE";
    public static final String TYPE_PURCHASE = "PURCHASE";

    private Long id;
    private Long userId;
    private String type;
    private Long productId;
    private Long orderId;
    private String detail;
    private LocalDateTime createdAt;

    /** 关联展示字段：商品名称、订单号与订单金额（商品或订单被删除时可能为空） */
    private String productName;
    private String orderNo;
    private BigDecimal amount;

    public String getTypeLabel() {
        return TYPE_PURCHASE.equals(type) ? "购买" : "浏览";
    }

    public String getTypeCss() {
        return TYPE_PURCHASE.equals(type) ? "chip-purchase" : "chip-browse";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
