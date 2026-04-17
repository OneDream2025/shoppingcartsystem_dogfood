package com.ecommerce.cart.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.cart.common.Result;
import com.ecommerce.cart.dto.ProductQueryDTO;
import com.ecommerce.cart.service.ProductService;
import com.ecommerce.cart.vo.ProductVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Resource
    private ProductService productService;

    @GetMapping("/page")
    public Result<Page<ProductVO>> getProductPage(@Validated ProductQueryDTO queryDTO) {
        return Result.success(productService.getProductPage(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<ProductVO> getProductDetail(@PathVariable Long id) {
        return Result.success(productService.getProductDetail(id));
    }
}
