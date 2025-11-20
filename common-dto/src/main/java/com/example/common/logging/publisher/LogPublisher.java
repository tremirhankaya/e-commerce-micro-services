package com.example.common.logging.publisher;

import com.example.common.logging.dto.LogMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LogPublisher {

    private static final Logger log = LoggerFactory.getLogger(LogPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${logging.rabbitmq.exchange:log.exchange}")
    private String logExchange;

    @Value("${logging.rabbitmq.routingkey:log.message}")
    private String logRoutingKey;

    public LogPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }


    public void publishLog(LogMessage logMessage) {
        if (logMessage == null) {
            log.warn("Gönderilmeye çalışılan log mesajı null.");
            return;
        }
        try {

            rabbitTemplate.convertAndSend(logExchange, logRoutingKey, logMessage);
            log.trace("Log mesajı RabbitMQ'ya gönderildi: {}", logMessage);
        } catch (Exception e) {
            log.error("!!! RabbitMQ'ya log mesajı gönderilemedi! Exchange: {}, RoutingKey: {}, Mesaj: {}",
                    logExchange, logRoutingKey, logMessage, e);
        }
    }
}