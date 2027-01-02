package az.ayxan.alert.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ konfiqurasiyası
 *
 * Exchange → Queue → Consumer (Notification Service)
 *
 * Exchange: mesajları qəbul edib routing key-ə görə queue-ya yönləndirir
 * Queue: mesajların gözlədiyi yer
 * Binding: exchange ilə queue-nun əlaqəsi
 */
@Configuration
public class RabbitMqConfig {

    @Value("${alert.rabbitmq.exchange}")
    private String exchange;

    @Value("${alert.rabbitmq.queue}")
    private String queue;

    @Value("${alert.rabbitmq.routing-key}")
    private String routingKey;

    // Exchange - Direct type (routing key ilə yönləndirir)
    @Bean
    public DirectExchange alertExchange() {
        return new DirectExchange(exchange);
    }

    // Queue - mesajların gözləndiyi yer
    @Bean
    public Queue alertQueue() {
        return QueueBuilder.durable(queue).build();
    }

    // Binding - exchange ilə queue-nu routing key ilə bağlayır
    @Bean
    public Binding alertBinding() {
        return BindingBuilder
                .bind(alertQueue())
                .to(alertExchange())
                .with(routingKey);
    }

    // JSON serialization - obyektləri JSON formatında göndərir
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // RabbitTemplate - mesaj göndərmək üçün
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
