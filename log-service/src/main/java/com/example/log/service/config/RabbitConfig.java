package com.example.log.service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
//env
    @Value("${logging.rabbitmq.exchange}") private String logExchange;
    @Value("${logging.rabbitmq.queue}")    private String logQueue;
    @Value("${logging.rabbitmq.routingkey}") private String logRoutingKey;

    @Bean TopicExchange logExchange() {
        return ExchangeBuilder.topicExchange(logExchange).durable(true).build();
    }

    @Bean Queue logQueue() {
        return QueueBuilder.durable(logQueue).build();
    }

    @Bean Binding logBinding() {
        return BindingBuilder.bind(logQueue()).to(logExchange()).with(logRoutingKey);
    }

    @Bean Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}