package com.ecommerce.cart.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class CartUpdateDTO {
    @NotNull(message = "购物车ID不能为空")
    private Long cartId;

    @Min(value = 1, message = "数量至少为1")
    private Integer quantity;

    private Integer selected;
}
