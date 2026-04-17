package com.ecommerce.cart.service;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.cart.common.BusinessException;
import com.ecommerce.cart.dto.OrderCreateDTO;
import com.ecommerce.cart.entity.Order;
import com.ecommerce.cart.entity.OrderItem;
import com.ecommerce.cart.entity.UserAddress;
import com.ecommerce.cart.enums.OrderStatusEnum;
import com.ecommerce.cart.mapper.OrderMapper;
import com.ecommerce.cart.vo.CartVO;
import com.ecommerce.cart.vo.OrderItemVO;
import com.ecommerce.cart.vo.OrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService extends ServiceImpl<OrderMapper, Order> {

    private static final Long DEFAULT_USER_ID = 1L;
    private static final int ORDER_EXPIRE_MINUTES = 30;

    @Resource
    private Snowflake snowflake;

    @Resource
    private CartService cartService;

    @Resource
    private UserAddressService addressService;

    @Resource
    private ProductService productService;

    @Resource
    private OrderItemService orderItemService;

    @Transactional(rollbackFor = Exception.class)
    public String createOrder(OrderCreateDTO createDTO) {
        Long userId = DEFAULT_USER_ID;

        List<CartVO> selectedCarts = cartService.getCartList().stream()
                .filter(cart -> cart.getSelected() == 1)
                .collect(Collectors.toList());

        if (selectedCarts.isEmpty()) {
            throw new BusinessException("请选择要结算的商品");
        }

        for (CartVO cart : selectedCarts) {
            if (cart.getQuantity() > cart.getStock()) {
                throw new BusinessException("商品【" + cart.getProductName() + "】库存不足");
            }
        }

        UserAddress address = addressService.getAddressDetail(createDTO.getAddressId());

        BigDecimal totalAmount = selectedCarts.stream()
                .map(cart -> cart.getPrice().multiply(new BigDecimal(cart.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String orderNo = String.valueOf(snowflake.nextId());

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setAddressId(createDTO.getAddressId());
        order.setReceiver(address.getReceiver());
        order.setPhone(address.getPhone());
        order.setAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setPayType(createDTO.getPayType());
        order.setStatus(OrderStatusEnum.WAIT_PAY.getCode());
        order.setRemark(createDTO.getRemark());
        order.setExpireTime(LocalDateTime.now().plusMinutes(ORDER_EXPIRE_MINUTES));
        save(order);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartVO cart : selectedCarts) {
            productService.deductStock(cart.getProductId(), cart.getQuantity());

            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(cart.getProductId());
            item.setProductName(cart.getProductName());
            item.setProductImage(cart.getProductImage());
            item.setSpec(cart.getSpec());
            item.setPrice(cart.getPrice());
            item.setQuantity(cart.getQuantity());
            item.setTotalPrice(cart.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            orderItems.add(item);
        }
        orderItemService.saveBatch(orderItems);

        cartService.clearSelectedCart();

        return orderNo;
    }

    public Page<OrderVO> getOrderPage(Integer pageNum, Integer pageSize, Integer status) {
        Page<Order> page = new Page<>(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        Long userId = DEFAULT_USER_ID;

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = page(page, wrapper);

        Page<OrderVO> voPage = new Page<>();
        BeanUtils.copyProperties(orderPage, voPage, "records");

        voPage.setRecords(orderPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));

        return voPage;
    }

    public OrderVO getOrderDetail(Long orderId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        OrderVO vo = convertToVO(order);

        List<OrderItem> items = orderItemService.list(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));

        vo.setItems(items.stream().map(item -> {
            OrderItemVO itemVO = new OrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList()));

        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (!OrderStatusEnum.WAIT_PAY.getCode().equals(order.getStatus())) {
            throw new BusinessException("该订单状态不可取消");
        }

        List<OrderItem> items = orderItemService.list(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));

        for (OrderItem item : items) {
            productService.restoreStock(item.getProductId(), item.getQuantity());
        }

        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getId, orderId)
                .set(Order::getStatus, OrderStatusEnum.CANCELED.getCode())
                .set(Order::getCancelTime, LocalDateTime.now());
        update(wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelExpiredOrders() {
        List<Order> expiredOrders = list(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatusEnum.WAIT_PAY.getCode())
                .lt(Order::getExpireTime, LocalDateTime.now()));

        for (Order order : expiredOrders) {
            cancelOrder(order.getId());
        }
    }

    private OrderVO convertToVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        OrderStatusEnum statusEnum = OrderStatusEnum.getByCode(order.getStatus());
        if (statusEnum != null) {
            vo.setStatusDesc(statusEnum.getDesc());
        }
        return vo;
    }
}
