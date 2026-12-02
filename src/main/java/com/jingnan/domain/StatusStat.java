package com.jingnan.domain;

import com.jingnan.common.OrderStatus;

/**
 * 销售报表：订单状态分布。
 */
public class StatusStat {

    private OrderStatus status;
    private long count;
    private int barPercent;

    public String getLabel() {
        return status == null ? "" : status.getLabel();
    }

    public String getCss() {
        return status == null ? "" : status.getCss();
    }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }

    public int getBarPercent() { return barPercent; }
    public void setBarPercent(int barPercent) { this.barPercent = barPercent; }
}
