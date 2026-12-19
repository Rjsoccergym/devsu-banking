package com.devsu.customer.infrastructure.configuration;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class RabbitConfiguration {

    public static final String CUSTOMER_EXCHANGE = "customer.events";
    public static final String CUSTOMER_QUEUE = "account.customer.events";
    public static final String CUSTOMER_ROUTING_KEY = "customer.changed";

    @Bean
    public DirectExchange customerExchange() {
        return new DirectExchange(CUSTOMER_EXCHANGE, true, false);
    }

    @Bean
    public Queue customerQueue() {
        return QueueBuilder.durable(CUSTOMER_QUEUE).build();
    }

    @Bean
    public Binding customerBinding(
            Queue customerQueue,
            DirectExchange customerExchange
    ) {
        return BindingBuilder
                .bind(customerQueue)
                .to(customerExchange)
                .with(CUSTOMER_ROUTING_KEY);
    }
}
