package com.ecommerce.cart.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderVO {
    private Long id;

    private String orderNo;

    private String receiver;

    private String phone;

    private String address;

    private BigDecimal totalAmount;

    private BigDecimal payAmount;

    private Integer payType;

    private Integer status;

    private String statusDesc;

    private String remark;

    private LocalDateTime expireTime;

    private LocalDateTime payTime;

    private LocalDateTime createTime;

    private List<OrderItemVO> items;
}
