package com.ecommerce.cart.dto;

import lombok.Data;

import javax.validation.constraints.Min;

@Data
public class ProductQueryDTO {
    private String keyword;

    private Long categoryId;

    @Min(value = 1, message = "页码不能小于1")
    private Integer pageNum = 1;

    @Min(value = 1, message = "每页数量不能小于1")
    private Integer pageSize = 12;
}
