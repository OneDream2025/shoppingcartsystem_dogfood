package com.ecommerce.cart.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductVO {
    private Long id;

    private Long categoryId;

    private String categoryName;

    private String name;

    private String image;

    private String description;

    private BigDecimal price;

    private Integer stock;

    private String spec;
}
