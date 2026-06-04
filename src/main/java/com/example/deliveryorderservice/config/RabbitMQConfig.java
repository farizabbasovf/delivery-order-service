package com.example.deliveryorderservice.config;

import com.rabbitmq.client.ConnectionFactory;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE = "order.exchange";

    public static final String ORDER_CREATED_ROUTING_KEY   = "order.created";
    public static final String ORDER_ASSIGNED_ROUTING_KEY  = "order.assigned";
    public static final String ORDER_DELIVERED_ROUTING_KEY = "order.delivered";

    public static final String CREATED_PAYMENT_Q      = "order.created.payment.queue";
    public static final String CREATED_NOTIFICATION_Q = "order.created.notification.queue";
    public static final String ASSIGNED_COURIER_Q      = "order.assigned.courier.queue";
    public static final String ASSIGNED_NOTIFICATION_Q = "order.assigned.notification.queue";
    public static final String DELIVERED_PAYMENT_Q     = "order.delivered.payment.queue";
    public static final String DELIVERED_COURIER_Q     = "order.delivered.courier.queue";
    public static final String DELIVERED_NOTIFICATION_Q= "order.delivered.notification.queue";

    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Declarables queuesAndBindings() {
        Queue createdPayment       = new Queue(CREATED_PAYMENT_Q, true);
        Queue createdNotification  = new Queue(CREATED_NOTIFICATION_Q, true);
        Queue assignedCourier      = new Queue(ASSIGNED_COURIER_Q, true);
        Queue assignedNotification = new Queue(ASSIGNED_NOTIFICATION_Q, true);
        Queue deliveredPayment     = new Queue(DELIVERED_PAYMENT_Q, true);
        Queue deliveredCourier     = new Queue(DELIVERED_COURIER_Q, true);
        Queue deliveredNotification= new Queue(DELIVERED_NOTIFICATION_Q, true);

        TopicExchange exchange = new TopicExchange(EXCHANGE, true, false);

        return new Declarables(
                createdPayment,       createdNotification,
                assignedCourier,      assignedNotification,
                deliveredPayment,     deliveredCourier,     deliveredNotification,

                BindingBuilder.bind(createdPayment).to(exchange).with(ORDER_CREATED_ROUTING_KEY),
                BindingBuilder.bind(createdNotification).to(exchange).with(ORDER_CREATED_ROUTING_KEY),
                BindingBuilder.bind(assignedCourier).to(exchange).with(ORDER_ASSIGNED_ROUTING_KEY),
                BindingBuilder.bind(assignedNotification).to(exchange).with(ORDER_ASSIGNED_ROUTING_KEY),
                BindingBuilder.bind(deliveredPayment).to(exchange).with(ORDER_DELIVERED_ROUTING_KEY),
                BindingBuilder.bind(deliveredCourier).to(exchange).with(ORDER_DELIVERED_ROUTING_KEY),
                BindingBuilder.bind(deliveredNotification).to(exchange).with(ORDER_DELIVERED_ROUTING_KEY)
        );
    }

    @Bean
    public RabbitTemplate rabbitTemplate(RabbitTemplate rabbitTemplate) {
        rabbitTemplate.setMessageConverter(new JacksonJsonMessageConverter());
        return rabbitTemplate;
    }
}
