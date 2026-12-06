package com.jingnan.service;

import com.jingnan.common.BusinessException;
import com.jingnan.common.ProductStatus;
import com.jingnan.dao.CartDao;
import com.jingnan.dao.ProductDao;
import com.jingnan.domain.CartItem;
import com.jingnan.domain.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车业务逻辑：数量校验、库存校验、合计金额。
 */
@Service
public class CartService {

    private final CartDao cartDao;
    private final ProductDao productDao;

    public CartService(CartDao cartDao, ProductDao productDao) {
        this.cartDao = cartDao;
        this.productDao = productDao;
    }

    public List<CartItem> items(long userId) {
        return cartDao.findByUser(userId);
    }

    public BigDecimal total(List<CartItem> items) {
        return items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void add(long userId, long productId, int quantity) {
        if (quantity < 1) {
            throw new BusinessException("购买数量至少为 1");
        }
        Product product = productDao.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在或已被删除"));
        if (product.getStatus() != ProductStatus.ON_SALE) {
            throw new BusinessException("该商品已下架");
        }
        int already = cartDao.findItem(userId, productId).map(CartItem::getQuantity).orElse(0);
        // 用 long 相加，避免 already + quantity 溢出成负数后绕过库存校验
        if ((long) already + quantity > product.getStock()) {
            throw new BusinessException("库存不足，当前仅剩 " + product.getStock() + " 件");
        }
        cartDao.addItem(userId, productId, quantity);
    }

    public void updateQuantity(long userId, long productId, int quantity) {
        if (quantity < 1) {
            throw new BusinessException("购买数量至少为 1");
        }
        Product product = productDao.findById(productId)
                .orElseThrow(() -> new BusinessException("商品不存在或已被删除"));
        if (quantity > product.getStock()) {
            throw new BusinessException("库存不足，当前仅剩 " + product.getStock() + " 件");
        }
        cartDao.updateQuantity(userId, productId, quantity);
    }

    public void remove(long userId, long productId) {
        cartDao.remove(userId, productId);
    }

    public int count(long userId) {
        return cartDao.countQuantity(userId);
    }
}


