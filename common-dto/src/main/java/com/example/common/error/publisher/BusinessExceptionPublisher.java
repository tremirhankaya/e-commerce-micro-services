package com.example.common.error.publisher;

import com.example.common.error.dto.BusinessExceptionMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class BusinessExceptionPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${error.rabbitmq.exchange:error.exchange}")
    private String errorExchange;

    @Value("${error.rabbitmq.routingkey:error.business.event}")
    private String errorRoutingKey;

    public BusinessExceptionPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishException(BusinessExceptionMessage message) {
        try {
            rabbitTemplate.convertAndSend(errorExchange, errorRoutingKey, message);
        } catch (Exception e) {
            System.err.println("!!! RabbitMQ'ya İŞ HATASI mesajı gönderilemedi: " + message);
        }
    }
}