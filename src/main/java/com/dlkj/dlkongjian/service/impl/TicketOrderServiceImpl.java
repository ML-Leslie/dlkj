package com.dlkj.dlkongjian.service.impl;

import java.time.LocalDateTime;
import java.util.Collections;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.dto.TicketOrderMessage;
import com.dlkj.dlkongjian.entity.SeckillTicket;
import com.dlkj.dlkongjian.entity.TicketOrder;
import com.dlkj.dlkongjian.mapper.TicketOrderMapper;
import com.dlkj.dlkongjian.service.ITicketOrderService;
import com.dlkj.dlkongjian.utils.RabbitMQConstants;
import com.dlkj.dlkongjian.utils.UserHolder;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TicketOrderServiceImpl extends ServiceImpl<TicketOrderMapper, TicketOrder> implements ITicketOrderService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private SeckillTicketService seckillTicketService;
    
    @Lazy
    @Autowired
    private ITicketOrderService proxy; // 懒加载自己，解决AOP失效

    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;

    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(new ClassPathResource("seckill.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);
    }

    @Override
    public Result seckillTicket(Long ticketId) {
        // 判断票过期没
        SeckillTicket seckillInfo = seckillTicketService.getById(ticketId);
        if (seckillInfo == null) {
            return Result.fail("优惠券/ 场地票不存在");
        }
        if(seckillInfo.getBeginTime().isAfter(LocalDateTime.now())) {
            return Result.fail("抢购还未开始");
        }
        if(seckillInfo.getEndTime().isBefore(LocalDateTime.now())) {
            return Result.fail("抢购已结束");
        }
        if(seckillInfo.getStock() <= 0) {
            return Result.fail("优惠券/ 场地票已被抢空");
        }

        
        // 执行 Lua 脚本验证库存和一人一单
        Long userId = UserHolder.getUser().getId();
        Long result = stringRedisTemplate.execute(SECKILL_SCRIPT, Collections.emptyList(), ticketId.toString(), userId.toString());
        if (result.intValue() != 0) {
            return Result.fail(result == 1 ? "场地已被抢空" : "您已成功预定，请勿重复抢票");
        }
        
        // 雪花算法生成订单 ID
        long orderId = IdWorker.getId();
        
        TicketOrderMessage message = new TicketOrderMessage(orderId, userId, ticketId);

        // 发送到 RabbitMQ 异步创建订单
        rabbitTemplate.convertAndSend(RabbitMQConstants.TICKET_ORDER_EXCHANGE, RabbitMQConstants.TICKET_ORDER_CREATE, message);

        // TODO
        // // 同时发送一条延迟消息，15分钟后检查支付状态
        // rabbitTemplate.convertAndSend(
        //     RabbitMQConstants.TICKET_DELAY_EXCHANGE, 
        //     RabbitMQConstants.TICKET_DELAY_CHECK, 
        //     orderId, 
        //     msg -> {
        //         msg.getMessageProperties().setDelay(15 * 60 * 1000);
        //         return msg;
        // });

        // 响应前端排队中或抢单成功
        return Result.ok(orderId);
    }

    /**
     * 创建订单的核心逻辑，包含扣库存和落库，保证事务一致性
     * @param message
     */
    @Transactional(rollbackFor = Exception.class)
    public void createTicketOrder(TicketOrderMessage message) {
        Long userId = message.getUserId();
        Long ticketId = message.getTicketId();
        Long orderId = message.getOrderId();

        // 扣减数据库库存 (使用乐观锁思想，WHERE id = ? AND stock > 0，防止极端情况超卖)
        boolean success = seckillTicketService.lambdaUpdate()
                .setSql("stock = stock - 1")
                .eq(SeckillTicket::getTicketId, ticketId)
                .gt(SeckillTicket::getStock, 0)
                .update();

        if (!success) {
            // Redis已经拦了，如果这里还是没扣成功，大概率是数据不一致导致的异常情况
            log.error("数据库扣减库存失败，可能发生数据不一致！ticketId: {}, orderId: {}", ticketId, orderId);
            return;
        }

        // 2. 创建订单并落库
        TicketOrder ticketOrder = new TicketOrder();
        ticketOrder.setId(orderId);
        ticketOrder.setUserId(userId);
        ticketOrder.setTicketId(ticketId);
        ticketOrder.setStatus(1); // 1：未支付

        // 插入数据库 (如果并发极高产生重复消息，这里会因为 orderId 唯一索引触发 DuplicateKeyException)
        save(ticketOrder);
    }
}
