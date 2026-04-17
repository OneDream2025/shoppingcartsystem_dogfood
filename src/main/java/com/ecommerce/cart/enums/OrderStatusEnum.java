package com.ecommerce.cart.enums;

import lombok.Getter;

@Getter
public enum OrderStatusEnum {
    WAIT_PAY(1, "待支付"),
    PAID(2, "已支付"),
    WAIT_SHIP(3, "待发货"),
    SHIPPED(4, "已发货"),
    FINISHED(5, "已完成"),
    CANCELED(6, "已取消");

    private final Integer code;
    private final String desc;

    OrderStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderStatusEnum getByCode(Integer code) {
        for (OrderStatusEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
