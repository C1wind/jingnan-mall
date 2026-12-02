package com.jingnan.domain;

import java.math.BigDecimal;

/**
 * 销售报表：分类销售占比中的一行。
 */
public class CategorySales {

    private String name;
    private BigDecimal amount = BigDecimal.ZERO;
    private long quantity;
    private int percent;
    private int barPercent;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public long getQuantity() { return quantity; }
    public void setQuantity(long quantity) { this.quantity = quantity; }

    public int getPercent() { return percent; }
    public void setPercent(int percent) { this.percent = percent; }

    public int getBarPercent() { return barPercent; }
    public void setBarPercent(int barPercent) { this.barPercent = barPercent; }
}
