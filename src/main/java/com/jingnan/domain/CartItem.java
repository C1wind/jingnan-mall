package com.jingnan.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车条目（与商品关联查询后携带商品信息）。
 */
public class CartItem {

    private Long id;
    private Long userId;
    private Long productId;
    private int quantity;
    private LocalDateTime createdAt;
    private Product product;

    /** 小计 = 单价 × 数量 */
    public BigDecimal getSubtotal() {
        if (product == null || product.getPrice() == null) {
            return BigDecimal.ZERO;
        }
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
}


