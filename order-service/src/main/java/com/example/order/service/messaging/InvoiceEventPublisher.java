package com.example.order.service.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class InvoiceEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${INVOICE_EXCHANGE}")
    private String exchange;

    @Value("${INVOICE_ROUTING_KEY}")
    private String routingKey;

    public void publish(Object payload) {
        rabbitTemplate.convertAndSend(exchange, routingKey, payload);
    }
}
