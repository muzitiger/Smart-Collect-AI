package com.ai.collection.common.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ配置类
 * 配置消息队列、交换机和绑定关系
 */
@Configuration
public class RabbitMQConfig {

    // 催收任务相关队列
    public static final String COLLECTION_TASK_QUEUE = "collection.task.queue";
    public static final String COLLECTION_TASK_EXCHANGE = "collection.task.exchange";
    public static final String COLLECTION_TASK_ROUTING_KEY = "collection.task.create";

    // 通知相关队列
    public static final String NOTIFICATION_QUEUE = "notification.queue";
    public static final String NOTIFICATION_EXCHANGE = "notification.exchange";
    public static final String NOTIFICATION_SMS_ROUTING_KEY = "notification.sms";
    public static final String NOTIFICATION_EMAIL_ROUTING_KEY = "notification.email";
    public static final String NOTIFICATION_VOICE_ROUTING_KEY = "notification.voice";

    // 信用分计算队列
    public static final String CREDIT_CALCULATION_QUEUE = "credit.calculation.queue";
    public static final String CREDIT_CALCULATION_EXCHANGE = "credit.calculation.exchange";
    public static final String CREDIT_CALCULATION_ROUTING_KEY = "credit.calculate";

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

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        return factory;
    }

    // 催收任务队列配置
    @Bean
    public Queue collectionTaskQueue() {
        return QueueBuilder.durable(COLLECTION_TASK_QUEUE).build();
    }

    @Bean
    public DirectExchange collectionTaskExchange() {
        return new DirectExchange(COLLECTION_TASK_EXCHANGE);
    }

    @Bean
    public Binding collectionTaskBinding() {
        return BindingBuilder.bind(collectionTaskQueue())
                .to(collectionTaskExchange())
                .with(COLLECTION_TASK_ROUTING_KEY);
    }

    // 通知队列配置
    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(NOTIFICATION_QUEUE).build();
    }

    @Bean
    public TopicExchange notificationExchange() {
        return new TopicExchange(NOTIFICATION_EXCHANGE);
    }

    @Bean
    public Binding notificationSmsBinding() {
        return BindingBuilder.bind(notificationQueue())
                .to(notificationExchange())
                .with(NOTIFICATION_SMS_ROUTING_KEY);
    }

    @Bean
    public Binding notificationEmailBinding() {
        return BindingBuilder.bind(notificationQueue())
                .to(notificationExchange())
                .with(NOTIFICATION_EMAIL_ROUTING_KEY);
    }

    @Bean
    public Binding notificationVoiceBinding() {
        return BindingBuilder.bind(notificationQueue())
                .to(notificationExchange())
                .with(NOTIFICATION_VOICE_ROUTING_KEY);
    }

    // 信用分计算队列配置
    @Bean
    public Queue creditCalculationQueue() {
        return QueueBuilder.durable(CREDIT_CALCULATION_QUEUE).build();
    }

    @Bean
    public DirectExchange creditCalculationExchange() {
        return new DirectExchange(CREDIT_CALCULATION_EXCHANGE);
    }

    @Bean
    public Binding creditCalculationBinding() {
        return BindingBuilder.bind(creditCalculationQueue())
                .to(creditCalculationExchange())
                .with(CREDIT_CALCULATION_ROUTING_KEY);
    }
}