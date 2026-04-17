package com.ecommerce.cart.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartVO {
    private Long id;

    private Long productId;

    private String productName;

    private String productImage;

    private String spec;

    private BigDecimal price;

    private Integer quantity;

    private Integer stock;

    private Integer selected;
}
