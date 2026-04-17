package com.ecommerce.cart.controller;

import com.ecommerce.cart.common.Result;
import com.ecommerce.cart.service.ProductCategoryService;
import com.ecommerce.cart.vo.CategoryVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class ProductCategoryController {

    @Resource
    private ProductCategoryService categoryService;

    @GetMapping("/tree")
    public Result<List<CategoryVO>> getCategoryTree() {
        return Result.success(categoryService.getCategoryTree());
    }
}
