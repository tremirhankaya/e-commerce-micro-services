package com.example.order.service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${INVOICE_EXCHANGE}") private String exchangeName;
    @Value("${INVOICE_ROUTING_KEY}") private String routingKey;
    @Value("${INVOICE_QUEUE}") private String queueName;

    @Bean
    public TopicExchange invoiceExchange() {
        return ExchangeBuilder.topicExchange(exchangeName).durable(true).build();
    }

    @Bean
    public Queue invoiceQueue() {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    public Binding invoiceBinding() {
        return BindingBuilder.bind(invoiceQueue()).to(invoiceExchange()).with(routingKey);
    }

    @Value("${logging.rabbitmq.exchange}")
    private String loggingExchangeName;

    @Bean
    public TopicExchange loggingExchange() {
        return ExchangeBuilder.topicExchange(loggingExchangeName).durable(true).build();
    }

    @Value("${error.rabbitmq.exchange}")
    private String errorExchangeName;

    @Value("${error.rabbitmq.routingkey}")
    private String errorRoutingKey;

    @Value("${error.rabbitmq.business.queue}")
    private String errorQueueName;

    @Bean
    public TopicExchange errorExchange() {
        return ExchangeBuilder.topicExchange(errorExchangeName).durable(true).build();
    }

    @Bean
    public Queue errorBusinessQueue() {
        return QueueBuilder.durable(errorQueueName).build();
    }

    @Bean
    public Binding errorBusinessBinding() {
        return BindingBuilder.bind(errorBusinessQueue())
                .to(errorExchange())
                .with(errorRoutingKey);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}