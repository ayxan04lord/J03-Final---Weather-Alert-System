package az.ayxan.weather.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AlertNotificationConsumer {

    @RabbitListener(queues = "${weather.rabbitmq.queue:weather.alert.queue}")
    public void handleAlertNotification(WeatherAlertMessage alertMessage) {
        log.warn("🔔 [RABBITMQ ALERT] Şəhər: {} | Qayda ID: {} | Faktiki dəyər: {} | Hədd: {} | Mesaj: {}",
                alertMessage.getCityName(),
                alertMessage.getAlertRuleId(),
                alertMessage.getRecordedValue(),
                alertMessage.getThresholdValue(),
                alertMessage.getMessage());
    }
}