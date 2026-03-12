package com.dlkj.dlkongjian.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketOrderMessage {
    private Long orderId;   // 订单ID
    private Long userId;    // 用户ID
    private Long ticketId;  // 场地/门票ID
}
