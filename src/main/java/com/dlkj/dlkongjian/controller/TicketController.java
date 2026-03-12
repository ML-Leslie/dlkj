package com.dlkj.dlkongjian.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.entity.Ticket;
import com.dlkj.dlkongjian.service.ITicketService;


@RestController
@RequestMapping("/ticket")
public class TicketController {
    @Autowired
    private ITicketService TicketService;

    /**
     * 新增普通券
     * @param ticket 优惠券信息
     * @return 优惠券id
     */
    @PostMapping
    public Result addTicket(@RequestBody Ticket ticket) {
        TicketService.save(ticket);
        return Result.ok(ticket.getId());
    }

    /**
     * 新增秒杀券
     * @param ticket 优惠券信息，包含秒杀信息
     * @return 优惠券id
     */
    @PostMapping("/seckill")
    public Result addSeckillTicket(@RequestBody Ticket ticket) {
        TicketService.addSeckillTicket(ticket);
        return Result.ok(ticket.getId());
    }

    /**
     * 查询场地的优惠券列表
     * @param venueId 场地id
     * @return 优惠券列表
     */
    @GetMapping("/list/{venueId}")
    public Result queryTicketOfShop(@PathVariable("venueId") Long venueId) {
       return TicketService.queryTicketOfVenue(venueId);
    }
}
