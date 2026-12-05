package com.jingnan.service;

import com.jingnan.common.BusinessException;
import com.jingnan.common.OrderStatus;
import com.jingnan.common.ProductStatus;
import com.jingnan.dao.CartDao;
import com.jingnan.dao.OrderDao;
import com.jingnan.dao.ProductDao;
import com.jingnan.domain.CartItem;
import com.jingnan.domain.Order;
import com.jingnan.domain.OrderItem;
import com.jingnan.domain.Product;
import com.jingnan.web.form.CheckoutForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单业务：从购物车创建订单（扣减库存）、模拟支付、取消（回补库存）、后台发货与确认收货。
 */
@Service
public class OrderService {

    private static final DateTimeFormatter ORDER_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderDao orderDao;
    private final CartDao cartDao;
    private final ProductDao productDao;
    private final MailService mailService;
    private final CustomerLogService customerLogService;

    public OrderService(OrderDao orderDao, CartDao cartDao, ProductDao productDao,
                        MailService mailService, CustomerLogService customerLogService) {
        this.orderDao = orderDao;
        this.cartDao = cartDao;
        this.productDao = productDao;
        this.mailService = mailService;
        this.customerLogService = customerLogService;
    }

    /**
     * 从购物车创建订单。整个过程在一个事务中：
     * 扣库存 -> 写订单 -> 写明细 -> 清空购物车，任一步失败全部回滚。
     */
    @Transactional
    public long createOrder(long userId, CheckoutForm form) {
        List<CartItem> items = cartDao.findByUser(userId);
        if (items.isEmpty()) {
            throw new BusinessException("购物车是空的，请先挑选商品");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            Product product = item.getProduct();
            if (product.getStatus() != ProductStatus.ON_SALE) {
                throw new BusinessException("商品「" + product.getName() + "」已下架，请从购物车移除");
            }
            int affected = productDao.decreaseStock(product.getId(), item.getQuantity());
            if (affected == 0) {
                throw new BusinessException("商品「" + product.getName() + "」库存不足，请调整数量");
            }
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setTotalAmount(total);
        order.setReceiverName(form.getReceiverName().trim());
        order.setReceiverPhone(form.getReceiverPhone().trim());
        order.setReceiverAddress(form.getReceiverAddress().trim());
        order.setRemark(form.getRemark() == null ? null : form.getRemark().trim());
        long orderId = orderDao.insert(order);

        for (CartItem item : items) {
            OrderItem oi = new OrderItem();
            oi.setOrderId(orderId);
            oi.setProductId(item.getProductId());
            oi.setProductName(item.getProduct().getName());
            oi.setProductImage(item.getProduct().getImageUrl());
            oi.setPrice(item.getProduct().getPrice());
            oi.setQuantity(item.getQuantity());
            oi.setSubtotal(item.getSubtotal());
            orderDao.insertItem(oi);
        }
        cartDao.clear(userId);
        return orderId;
    }

    private String generateOrderNo() {
        return "JN" + LocalDateTime.now().format(ORDER_NO_FORMAT)
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
    }

    /** 读取订单并校验归属（顾客只能看自己的订单） */
    public Order getOwnedOrder(long orderId, long userId) {
        Order order = orderDao.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (order.getUserId() != userId) {
            throw new BusinessException("无权查看该订单");
        }
        order.setItems(orderDao.findItems(orderId));
        return order;
    }

    /** 模拟支付：待付款 -> 待发货，并生成付款成功邮件、记录购买日志 */
    @Transactional
    public void pay(long orderId, long userId) {
        Order order = getOwnedOrder(orderId, userId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException("当前订单状态不可支付");
        }
        if (orderDao.markPaid(orderId) == 0) {
            throw new BusinessException("订单状态已变化，请刷新页面后重试");
        }
        Order paid = getOwnedOrder(orderId, userId);
        mailService.sendPaymentMail(paid);
        customerLogService.recordPurchase(paid);
    }

    /** 取消未付款订单并回补库存 */
    @Transactional
    public void cancel(long orderId, long userId) {
        Order order = getOwnedOrder(orderId, userId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException("只有待付款订单可以取消");
        }
        if (orderDao.markCancelled(orderId) == 0) {
            throw new BusinessException("订单状态已变化，请刷新页面后重试");
        }
        restoreStock(order);
    }

    /** 后台发货：待发货 -> 已发货，并生成发货通知邮件 */
    @Transactional
    public void ship(long orderId, String trackingNo) {
        String tracking = trackingNo == null ? "" : trackingNo.trim();
        if (tracking.isEmpty()) {
            throw new BusinessException("请填写快递单号");
        }
        if (tracking.length() > 64) {
            throw new BusinessException("快递单号最多 64 个字符");
        }
        Order order = getOrder(orderId);
        if (order.getStatus() != OrderStatus.PAID) {
            throw new BusinessException("只有待发货订单可以发货");
        }
        if (orderDao.markShipped(orderId, tracking) == 0) {
            throw new BusinessException("订单状态已变化，请刷新页面后重试");
        }
        mailService.sendShippedMail(getOrder(orderId));
    }

    /** 确认收货：已发货 -> 已完成 */
    @Transactional
    public void confirm(long orderId, long userId) {
        Order order = getOwnedOrder(orderId, userId);
        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new BusinessException("只有已发货订单可以确认收货");
        }
        if (orderDao.markCompleted(orderId) == 0) {
            throw new BusinessException("订单状态已变化，请刷新页面后重试");
        }
    }

    /** 后台取消未付款订单并回补库存 */
    @Transactional
    public void adminCancel(long orderId) {
        Order order = getOrder(orderId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException("只有待付款订单可以取消");
        }
        if (orderDao.markCancelled(orderId) == 0) {
            throw new BusinessException("订单状态已变化，请刷新页面后重试");
        }
        restoreStock(order);
    }

    private Order getOrder(long orderId) {
        Order order = orderDao.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        order.setItems(orderDao.findItems(orderId));
        return order;
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            if (item.getProductId() != null) {
                productDao.increaseStock(item.getProductId(), item.getQuantity());
            }
        }
    }
}
