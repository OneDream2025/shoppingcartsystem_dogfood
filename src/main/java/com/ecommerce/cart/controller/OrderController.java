package com.ecommerce.cart.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.cart.common.Result;
import com.ecommerce.cart.dto.OrderCreateDTO;
import com.ecommerce.cart.service.OrderService;
import com.ecommerce.cart.vo.OrderVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Resource
    private OrderService orderService;

    @PostMapping("/create")
    public Result<String> createOrder(@Validated @RequestBody OrderCreateDTO createDTO) {
        return Result.success(orderService.createOrder(createDTO));
    }

    @GetMapping("/page")
    public Result<Page<OrderVO>> getOrderPage(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(orderService.getOrderPage(pageNum, pageSize, status));
    }

    @GetMapping("/{id}")
    public Result<OrderVO> getOrderDetail(@PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }

    @PutMapping("/cancel/{id}")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return Result.success();
    }
}
