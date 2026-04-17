package com.ecommerce.cart.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class OrderCreateDTO {
    @NotNull(message = "收货地址ID不能为空")
    private Long addressId;

    private Integer payType;

    private String remark;
}
