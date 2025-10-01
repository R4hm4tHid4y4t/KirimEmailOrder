package com.rahmat.data_sender.config;


import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;



@Configuration
public class RabbitMQConfig {
    
    // Order Email Queue
    public static final String ORDER_EMAIL_QUEUE = "order.email.queue";
    public static final String ORDER_EMAIL_EXCHANGE = "order.email.exchange";
    public static final String ORDER_EMAIL_ROUTING_KEY = "order.email.routing.key";
    public static final String EMAIL_EXCHANGE = "your-email-exchange-name";
    public static final String EMAIL_ROUTING_KEY = "your-email-routing-key";
    
    @Bean
    public Queue orderEmailQueue() {
        return QueueBuilder.durable(ORDER_EMAIL_QUEUE).build();
    }
    
    @Bean
    public DirectExchange orderEmailExchange() {
        return new DirectExchange(ORDER_EMAIL_EXCHANGE);
    }
    
    @Bean
    public Binding orderEmailBinding() {
        return BindingBuilder
            .bind(orderEmailQueue())
            .to(orderEmailExchange())
            .with(ORDER_EMAIL_ROUTING_KEY);
    }
    
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}