package com.ecommerce.cart.controller;

import com.ecommerce.cart.common.Result;
import com.ecommerce.cart.dto.CartAddDTO;
import com.ecommerce.cart.dto.CartUpdateDTO;
import com.ecommerce.cart.service.CartService;
import com.ecommerce.cart.vo.CartVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Resource
    private CartService cartService;

    @GetMapping("/list")
    public Result<List<CartVO>> getCartList() {
        return Result.success(cartService.getCartList());
    }

    @GetMapping("/total")
    public Result<BigDecimal> getSelectedTotal() {
        return Result.success(cartService.calculateSelectedTotal());
    }

    @PostMapping("/add")
    public Result<Void> addToCart(@Validated @RequestBody CartAddDTO addDTO) {
        cartService.addToCart(addDTO);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> updateCart(@Validated @RequestBody CartUpdateDTO updateDTO) {
        cartService.updateCart(updateDTO);
        return Result.success();
    }

    @DeleteMapping("/{cartId}")
    public Result<Void> deleteCart(@PathVariable Long cartId) {
        cartService.deleteCart(cartId);
        return Result.success();
    }

    @PutMapping("/select-all")
    public Result<Void> selectAll(@RequestBody Map<String, Integer> params) {
        cartService.toggleSelectAll(params.get("selected"));
        return Result.success();
    }
}
