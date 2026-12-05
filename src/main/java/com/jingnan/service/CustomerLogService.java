package com.jingnan.service;

import com.jingnan.dao.CustomerLogDao;
import com.jingnan.domain.CustomerLog;
import com.jingnan.domain.Order;
import com.jingnan.domain.Product;
import org.springframework.stereotype.Service;

/**
 * 客户行为日志：浏览商品详情时记一条浏览记录，订单支付成功后记一条购买记录。
 */
@Service
public class CustomerLogService {

    private final CustomerLogDao customerLogDao;

    public CustomerLogService(CustomerLogDao customerLogDao) {
        this.customerLogDao = customerLogDao;
    }

    /** 记录顾客浏览商品详情 */
    public void recordBrowse(long userId, Product product) {
        CustomerLog log = new CustomerLog();
        log.setUserId(userId);
        log.setType(CustomerLog.TYPE_BROWSE);
        log.setProductId(product.getId());
        log.setDetail("浏览商品详情");
        customerLogDao.insert(log);
    }

    /** 记录顾客完成支付，一条日志对应一笔订单 */
    public void recordPurchase(Order order) {
        CustomerLog log = new CustomerLog();
        log.setUserId(order.getUserId());
        log.setType(CustomerLog.TYPE_PURCHASE);
        log.setOrderId(order.getId());
        log.setDetail("支付成功，共 " + order.getTotalQuantity() + " 件商品");
        customerLogDao.insert(log);
    }
}
