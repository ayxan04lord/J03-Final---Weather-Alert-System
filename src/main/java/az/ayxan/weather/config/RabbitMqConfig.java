package az.ayxan.weather.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Value("${weather.rabbitmq.exchange:weather.alert.exchange}")
    private String exchangeName;

    @Value("${weather.rabbitmq.queue:weather.alert.queue}")
    private String queueName;

    @Value("${weather.rabbitmq.routing-key:weather.alert.routing-key}")
    private String routingKey;

    @Bean
    public DirectExchange weatherAlertExchange() {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    public Queue weatherAlertQueue() {
        return new Queue(queueName, true);
    }

    @Bean
    public Binding weatherAlertBinding(Queue weatherAlertQueue, DirectExchange weatherAlertExchange) {
        return BindingBuilder
                .bind(weatherAlertQueue)
                .to(weatherAlertExchange)
                .with(routingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter jsonMessageConverter
    ) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }
}