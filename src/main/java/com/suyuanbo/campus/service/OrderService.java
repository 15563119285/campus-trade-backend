package com.suyuanbo.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.suyuanbo.campus.common.BusinessException;
import com.suyuanbo.campus.dto.OrderCreateRequest;
import com.suyuanbo.campus.entity.Product;
import com.suyuanbo.campus.entity.TradeOrder;
import com.suyuanbo.campus.entity.User;
import com.suyuanbo.campus.mapper.ProductMapper;
import com.suyuanbo.campus.mapper.TradeOrderMapper;
import com.suyuanbo.campus.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final DateTimeFormatter ORDER_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final TradeOrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    public OrderService(TradeOrderMapper orderMapper,
                        ProductMapper productMapper,
                        UserMapper userMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
    }

    @Transactional
    public TradeOrder create(Long buyerId, OrderCreateRequest request) {
        Product product = productMapper.selectById(request.productId());
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        if (buyerId.equals(product.getSellerId())) {
            throw new BusinessException("不能购买自己发布的商品");
        }
        if (product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException("商品当前不可购买");
        }

        int locked = productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, product.getId())
                .eq(Product::getStatus, 1)
                .set(Product::getStatus, 2));
        if (locked == 0) {
            throw new BusinessException("商品已被其他用户抢先下单");
        }

        TradeOrder order = new TradeOrder();
        order.setOrderNo(generateOrderNo());
        order.setProductId(product.getId());
        order.setBuyerId(buyerId);
        order.setSellerId(product.getSellerId());
        order.setAmount(product.getPrice());
        order.setStatus(1);
        order.setRemark(request.remark());
        orderMapper.insert(order);

        return detail(order.getId());
    }

    public Page<TradeOrder> page(Long userId, String role, Long pageNo, Long size, Integer status) {
        Page<TradeOrder> page = new Page<>(pageNo == null ? 1 : pageNo, size == null ? 10 : size);
        LambdaQueryWrapper<TradeOrder> wrapper = new LambdaQueryWrapper<>();

        if ("seller".equalsIgnoreCase(role)) {
            wrapper.eq(TradeOrder::getSellerId, userId);
        } else {
            wrapper.eq(TradeOrder::getBuyerId, userId);
        }
        if (status != null) {
            wrapper.eq(TradeOrder::getStatus, status);
        }
        wrapper.orderByDesc(TradeOrder::getCreateTime);

        orderMapper.selectPage(page, wrapper);
        enrich(page.getRecords());
        return page;
    }

    public TradeOrder detail(Long id) {
        TradeOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        enrich(List.of(order));
        return order;
    }

    @Transactional
    public void complete(Long userId, Long orderId) {
        TradeOrder order = getOrder(orderId);
        if (!userId.equals(order.getBuyerId())) {
            throw new BusinessException(403, "只有买家可以确认完成");
        }
        if (order.getStatus() == null || order.getStatus() != 1) {
            throw new BusinessException("当前订单状态不能确认完成");
        }
        order.setStatus(2);
        orderMapper.updateById(order);
    }

    @Transactional
    public void cancel(Long userId, Long orderId) {
        TradeOrder order = getOrder(orderId);
        if (!userId.equals(order.getBuyerId()) && !userId.equals(order.getSellerId())) {
            throw new BusinessException(403, "只能取消自己的订单");
        }
        if (order.getStatus() == null || order.getStatus() != 1) {
            throw new BusinessException("当前订单状态不能取消");
        }

        order.setStatus(3);
        orderMapper.updateById(order);

        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, order.getProductId())
                .eq(Product::getStatus, 2)
                .set(Product::getStatus, 1));
    }

    private TradeOrder getOrder(Long orderId) {
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return order;
    }

    private String generateOrderNo() {
        return "T" + LocalDateTime.now().format(ORDER_TIME_FORMAT)
                + ThreadLocalRandom.current().nextInt(100, 1000);
    }

    private void enrich(List<TradeOrder> orders) {
        if (orders == null || orders.isEmpty()) {
            return;
        }

        Set<Long> productIds = orders.stream().map(TradeOrder::getProductId).collect(Collectors.toSet());
        Set<Long> userIds = orders.stream()
                .flatMap(o -> List.of(o.getBuyerId(), o.getSellerId()).stream())
                .collect(Collectors.toSet());

        Map<Long, Product> productMap = productIds.isEmpty() ? Collections.emptyMap()
                : productMapper.selectList(new LambdaQueryWrapper<Product>().in(Product::getId, productIds))
                .stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        Map<Long, String> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : userMapper.selectList(new LambdaQueryWrapper<User>().in(User::getId, userIds))
                .stream()
                .collect(Collectors.toMap(User::getId,
                        u -> u.getNickname() != null ? u.getNickname() : u.getUsername()));

        for (TradeOrder order : orders) {
            Product product = productMap.get(order.getProductId());
            if (product != null) {
                order.setProductTitle(product.getTitle());
                order.setProductImage(product.getCoverImage());
            }
            order.setBuyerName(userMap.get(order.getBuyerId()));
            order.setSellerName(userMap.get(order.getSellerId()));
        }
    }
}
