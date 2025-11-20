package com.example.customer.service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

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
    public Queue errorBusinessQueue() { // Metot adını değiştirdim çakışmasın diye
        return QueueBuilder.durable(errorQueueName).build();
    }

    @Bean
    public Binding errorBusinessBinding() { // Metot adını değiştirdim
        return BindingBuilder.bind(errorBusinessQueue())
                .to(errorExchange())
                .with(errorRoutingKey);
    }


    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}