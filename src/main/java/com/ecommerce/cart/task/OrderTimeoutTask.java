package com.ecommerce.cart.task;

import com.ecommerce.cart.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class OrderTimeoutTask {

    @Resource
    private OrderService orderService;

    @Scheduled(cron = "0 */1 * * * ?")
    public void cancelExpiredOrders() {
        log.info("开始执行订单超时取消任务");
        orderService.cancelExpiredOrders();
        log.info("订单超时取消任务执行完成");
    }
}
