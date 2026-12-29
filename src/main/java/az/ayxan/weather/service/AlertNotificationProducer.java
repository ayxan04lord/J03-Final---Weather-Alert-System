package az.ayxan.weather.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertNotificationProducer {

    private final RabbitTemplate rabbitTemplate;

    @Value("${weather.rabbitmq.exchange:weather.alert.exchange}")
    private String exchangeName;

    @Value("${weather.rabbitmq.routing-key:weather.alert.routing-key}")
    private String routingKey;

    public boolean sendAlertNotification(WeatherAlertMessage alertMessage) {
        try {
            rabbitTemplate.convertAndSend(exchangeName, routingKey, alertMessage);
            log.info("RabbitMQ-ya xəbərdarlıq mesajı göndərildi | Şəhər: {} | Log ID: {}",
                    alertMessage.getCityName(), alertMessage.getAlertLogId());
            return true;
        } catch (AmqpException ex) {
            log.error("RabbitMQ-ya mesaj göndərilə bilmədi | Log ID: {} | Xəta: {}",
                    alertMessage.getAlertLogId(), ex.getMessage());
            return false;
        }
    }
}