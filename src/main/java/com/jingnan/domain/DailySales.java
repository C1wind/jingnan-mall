package com.jingnan.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 销售报表：某一天的销售额。
 */
public class DailySales {

    private LocalDate day;
    private BigDecimal amount = BigDecimal.ZERO;
    private long orderCount;
    /** 用于页面柱状图的高度百分比（0-100） */
    private int barPercent;

    public String getLabel() {
        return day == null ? "" : day.getMonthValue() + "/" + day.getDayOfMonth();
    }

    public LocalDate getDay() { return day; }
    public void setDay(LocalDate day) { this.day = day; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public long getOrderCount() { return orderCount; }
    public void setOrderCount(long orderCount) { this.orderCount = orderCount; }

    public int getBarPercent() { return barPercent; }
    public void setBarPercent(int barPercent) { this.barPercent = barPercent; }
}
