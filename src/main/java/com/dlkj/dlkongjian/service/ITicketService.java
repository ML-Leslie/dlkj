package com.dlkj.dlkongjian.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.entity.Ticket;

public interface ITicketService extends IService<Ticket> {

    void addSeckillTicket(Ticket ticket);

    Result queryTicketOfVenue(Long venueId);

    
} 
