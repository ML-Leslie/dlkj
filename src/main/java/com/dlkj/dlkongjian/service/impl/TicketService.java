package com.dlkj.dlkongjian.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.entity.SeckillTicket;
import com.dlkj.dlkongjian.entity.Ticket;
import com.dlkj.dlkongjian.mapper.TicketMapper;
import com.dlkj.dlkongjian.service.ISeckillTicketService;
import com.dlkj.dlkongjian.service.ITicketService;
import com.dlkj.dlkongjian.utils.RedisConstants;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TicketService extends ServiceImpl<TicketMapper,Ticket> implements ITicketService {
    
    @Autowired
    private ISeckillTicketService seckillTickService;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    
    @Override
    public void addSeckillTicket(Ticket ticket) {
        save(ticket);
        // 保存秒杀信息到秒杀表，关联优惠券id
        SeckillTicket seckillInfo = new SeckillTicket();
        seckillInfo.setTicketId(ticket.getId());
        seckillInfo.setStock(ticket.getStock());
        seckillInfo.setBeginTime(ticket.getBeginTime());
        seckillInfo.setEndTime(ticket.getEndTime());

        seckillTickService.save(seckillInfo);
        // 保存到 redis 中
        stringRedisTemplate.opsForValue().set(RedisConstants.SECKILL_STOCK_KEY + ticket.getId(), ticket.getStock().toString());
    }

    @Override
    public Result queryTicketOfVenue(Long venueId) {
        // 查询场地的优惠券列表，包含普通券和秒杀券，但 status 为 1 的才返回
        List<Ticket> tickets = list(new QueryWrapper<Ticket>().eq("venue_id", venueId).eq("status", 1));
        return Result.ok(tickets);
    }
    
}
