package com.jingnan.domain;

import java.math.BigDecimal;

/**
 * 销售报表：商品销量排行中的一行。
 */
public class ProductSales {

    private String name;
    private long quantity;
    private BigDecimal amount = BigDecimal.ZERO;
    private int barPercent;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getQuantity() { return quantity; }
    public void setQuantity(long quantity) { this.quantity = quantity; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public int getBarPercent() { return barPercent; }
    public void setBarPercent(int barPercent) { this.barPercent = barPercent; }
}
