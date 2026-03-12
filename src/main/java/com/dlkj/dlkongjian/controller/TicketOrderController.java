package com.dlkj.dlkongjian.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.service.ITicketOrderService;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/ticket-order")
public class TicketOrderController {
    
    @Autowired
    private ITicketOrderService ticketOrderService;

    @PostMapping("/seckill/{id}")
    public Result seckillTicket(@PathVariable("id") Long id) {
        return ticketOrderService.seckillTicket(id);
    }
    
}
