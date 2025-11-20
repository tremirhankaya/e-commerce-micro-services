package com.example.error.audit.service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${error.rabbitmq.exchange}") private String errorExchange;
    @Value("${error.rabbitmq.queue}")    private String errorQueue;
    @Value("${error.rabbitmq.routingkey}") private String errorRoutingKey;

    @Bean
    TopicExchange errorExchange() {
        return ExchangeBuilder.topicExchange(errorExchange).durable(true).build();
    }

    @Bean
    Queue errorQueue() {
        return QueueBuilder.durable(errorQueue).build();
    }

    @Bean
    Binding errorBinding() {
        return BindingBuilder.bind(errorQueue()).to(errorExchange()).with(errorRoutingKey);
    }

    @Bean
    Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}