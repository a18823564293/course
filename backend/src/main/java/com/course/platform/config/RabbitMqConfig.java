package com.course.platform.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public Queue aiQueue(@Value("${platform.ai.queue}") String queueName) {
        return new Queue(queueName, true);
    }

    @Bean
    public DirectExchange aiExchange(@Value("${platform.ai.exchange}") String exchangeName) {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    public Binding aiBinding(Queue aiQueue,
                             DirectExchange aiExchange,
                             @Value("${platform.ai.routing-key}") String routingKey) {
        return BindingBuilder.bind(aiQueue).to(aiExchange).with(routingKey);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
