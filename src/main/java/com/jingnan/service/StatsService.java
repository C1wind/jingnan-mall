package com.jingnan.service;

import com.jingnan.common.OrderStatus;
import com.jingnan.dao.OrderDao;
import com.jingnan.dao.ProductDao;
import com.jingnan.domain.CategorySales;
import com.jingnan.domain.DailySales;
import com.jingnan.domain.ProductSales;
import com.jingnan.domain.StatsReport;
import com.jingnan.domain.StatusStat;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 销售统计：补齐日期、计算占比与图表宽度。
 */
@Service
public class StatsService {

    private static final int TREND_DAYS = 14;

    private final OrderDao orderDao;
    private final ProductDao productDao;

    public StatsService(OrderDao orderDao, ProductDao productDao) {
        this.orderDao = orderDao;
        this.productDao = productDao;
    }

    public StatsReport build() {
        StatsReport report = new StatsReport();
        BigDecimal revenue = orderDao.totalRevenue();
        long orders = orderDao.countAll();
        report.setTotalRevenue(revenue);
        report.setTotalOrders(orders);
        report.setAvgOrderValue(orders == 0 ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(orders), 2, RoundingMode.HALF_UP));
        report.setTodayRevenue(orderDao.revenueOn(LocalDate.now()));
        report.setTodayOrders(orderDao.countOn(LocalDate.now()));
        report.setOnSaleProducts(productDao.countOnSale());
        report.setLowStockCount(productDao.countLowStock(10));

        List<StatusStat> statusList = new ArrayList<>();
        Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
        for (StatusStat s : orderDao.countGroupByStatus()) {
            counts.put(s.getStatus(), s.getCount());
        }
        long total = Math.max(orders, 1);
        for (OrderStatus status : OrderStatus.values()) {
            StatusStat stat = new StatusStat();
            stat.setStatus(status);
            stat.setCount(counts.getOrDefault(status, 0L));
            stat.setBarPercent((int) Math.round(stat.getCount() * 100.0 / total));
            statusList.add(stat);
        }
        report.setStatusStats(statusList);
        report.setPendingShipCount(counts.getOrDefault(OrderStatus.PAID, 0L));

        // 补齐最近 14 天没有订单的日期，保证图表连续
        Map<LocalDate, DailySales> existing = new HashMap<>();
        for (DailySales d : orderDao.dailyRevenue(TREND_DAYS)) {
            existing.put(d.getDay(), d);
        }
        List<DailySales> trend = new ArrayList<>();
        BigDecimal maxDaily = BigDecimal.ZERO;
        for (int i = TREND_DAYS - 1; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            DailySales d = existing.getOrDefault(day, new DailySales());
            d.setDay(day);
            trend.add(d);
            maxDaily = maxDaily.max(d.getAmount());
        }
        for (DailySales d : trend) {
            d.setBarPercent(percentOf(d.getAmount(), maxDaily));
        }
        report.setDailySales(trend);

        List<ProductSales> top = orderDao.topProducts(5);
        long maxQty = top.stream().mapToLong(ProductSales::getQuantity).max().orElse(0);
        for (ProductSales p : top) {
            p.setBarPercent(maxQty == 0 ? 0 : (int) Math.round(p.getQuantity() * 100.0 / maxQty));
        }
        report.setTopProducts(top);

        List<CategorySales> categories = orderDao.categoryRevenue();
        BigDecimal categoryTotal = categories.stream().map(CategorySales::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        for (CategorySales c : categories) {
            c.setPercent(categoryTotal.signum() == 0 ? 0
                    : c.getAmount().multiply(BigDecimal.valueOf(100)).divide(categoryTotal, 0, RoundingMode.HALF_UP).intValue());
            c.setBarPercent(percentOf(c.getAmount(), categoryTotal));
        }
        report.setCategoryStats(categories);
        return report;
    }

    private static int percentOf(BigDecimal value, BigDecimal max) {
        if (value == null || max == null || max.signum() == 0 || value.signum() == 0) {
            return 0;
        }
        int p = value.multiply(BigDecimal.valueOf(100)).divide(max, 0, RoundingMode.HALF_UP).intValue();
        return Math.max(p, 4);
    }
}
