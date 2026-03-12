package com.dlkj.dlkongjian.listener;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import com.dlkj.dlkongjian.dto.TicketOrderMessage;
import com.dlkj.dlkongjian.service.ITicketOrderService;
import com.dlkj.dlkongjian.utils.RabbitMQConstants;
import com.dlkj.dlkongjian.utils.RedisConstants;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TicketOrderListener {

    @Autowired
    private ITicketOrderService ticketOrderService; // 自动走Spring AOP事务代理

    @Autowired
    private RedissonClient redissonClient;

    @RabbitListener(queues = RabbitMQConstants.TICKET_ORDER_CREATE)
    public void listenTicketOrderCreate(TicketOrderMessage message) {
        Long userId = message.getUserId();
        Long orderId = message.getOrderId();
        
        RLock lock = redissonClient.getLock(RedisConstants.TICKET_ORDER_LOCK_KEY + userId);
        boolean isLock = lock.tryLock();
        if (!isLock) {
            log.warn("获取分布式锁失败，可能是重复投递, userId: {}", userId);
            return;
        }
        try {
            ticketOrderService.createTicketOrder(message);
            log.info("异步订单创建成功！orderId: {}", orderId);
        } catch (DuplicateKeyException e) {
            log.warn("订单重复插入，已忽略, orderId: {}", orderId);
        } finally {
            if (lock.isHeldByCurrentThread()) lock.unlock();
        }
        // 其他异常不 catch → 抛给 Spring → 触发重试 → 耗尽后 RepublishMessageRecoverer
    }
}