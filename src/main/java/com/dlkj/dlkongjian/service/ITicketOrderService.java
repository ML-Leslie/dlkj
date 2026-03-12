package com.dlkj.dlkongjian.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.dto.TicketOrderMessage;
import com.dlkj.dlkongjian.entity.TicketOrder;

public interface ITicketOrderService extends IService<TicketOrder> {

    Result seckillTicket(Long id);

    public void createTicketOrder(TicketOrderMessage message);
    
}
