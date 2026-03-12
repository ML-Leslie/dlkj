package com.dlkj.dlkongjian.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.dlkj.dlkongjian.utils.RabbitMQConstants;

@Configuration
public class RabbitMQConfig {
    @Bean
    public MessageConverter messageConverter() {
        // 使用 Jackson 将消息体转化为 JSON
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public DirectExchange ticketOrderExchange() {
        return new DirectExchange(RabbitMQConstants.TICKET_ORDER_EXCHANGE, true, false);
    }

    @Bean
    public Queue ticketOrderQueue() {
        return new Queue(RabbitMQConstants.TICKET_ORDER_CREATE, true);
    }

    @Bean
    public Binding ticketOrderBinding(Queue ticketOrderQueue, DirectExchange ticketOrderExchange) {
        return BindingBuilder.bind(ticketOrderQueue)
                .to(ticketOrderExchange)
                .with(RabbitMQConstants.TICKET_ORDER_CREATE);
    }
}
