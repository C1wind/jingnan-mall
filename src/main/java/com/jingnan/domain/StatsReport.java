package com.jingnan.domain;

import java.math.BigDecimal;
import java.util.List;

/**
 * 后台销售统计报表的聚合数据。
 */
public class StatsReport {

    private BigDecimal totalRevenue = BigDecimal.ZERO;
    private BigDecimal todayRevenue = BigDecimal.ZERO;
    private BigDecimal avgOrderValue = BigDecimal.ZERO;
    private long totalOrders;
    private long todayOrders;
    private long onSaleProducts;
    private long lowStockCount;
    private long pendingShipCount;
    private List<DailySales> dailySales;
    private List<StatusStat> statusStats;
    private List<ProductSales> topProducts;
    private List<CategorySales> categoryStats;

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public BigDecimal getTodayRevenue() { return todayRevenue; }
    public void setTodayRevenue(BigDecimal todayRevenue) { this.todayRevenue = todayRevenue; }

    public BigDecimal getAvgOrderValue() { return avgOrderValue; }
    public void setAvgOrderValue(BigDecimal avgOrderValue) { this.avgOrderValue = avgOrderValue; }

    public long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(long totalOrders) { this.totalOrders = totalOrders; }

    public long getTodayOrders() { return todayOrders; }
    public void setTodayOrders(long todayOrders) { this.todayOrders = todayOrders; }

    public long getOnSaleProducts() { return onSaleProducts; }
    public void setOnSaleProducts(long onSaleProducts) { this.onSaleProducts = onSaleProducts; }

    public long getLowStockCount() { return lowStockCount; }
    public void setLowStockCount(long lowStockCount) { this.lowStockCount = lowStockCount; }

    public long getPendingShipCount() { return pendingShipCount; }
    public void setPendingShipCount(long pendingShipCount) { this.pendingShipCount = pendingShipCount; }

    public List<DailySales> getDailySales() { return dailySales; }
    public void setDailySales(List<DailySales> dailySales) { this.dailySales = dailySales; }

    public List<StatusStat> getStatusStats() { return statusStats; }
    public void setStatusStats(List<StatusStat> statusStats) { this.statusStats = statusStats; }

    public List<ProductSales> getTopProducts() { return topProducts; }
    public void setTopProducts(List<ProductSales> topProducts) { this.topProducts = topProducts; }

    public List<CategorySales> getCategoryStats() { return categoryStats; }
    public void setCategoryStats(List<CategorySales> categoryStats) { this.categoryStats = categoryStats; }
}
