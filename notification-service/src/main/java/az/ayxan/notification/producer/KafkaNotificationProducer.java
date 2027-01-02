package az.ayxan.notification.producer;

import az.ayxan.notification.dto.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaNotificationProducer {

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    @Value("${notification.kafka.topics.weather-alerts:weather-alerts-topic}")
    private String weatherAlertsTopic;

    public void sendNotificationEvent(NotificationEvent event) {
        try {
            log.info("📤 Kafka-ya event göndərilir: topic={}, eventId={}", weatherAlertsTopic, event.getEventId());
            
            CompletableFuture<SendResult<String, NotificationEvent>> future = 
                kafkaTemplate.send(weatherAlertsTopic, event.getEventId(), event);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("✅ Kafka-ya uğurla göndərildi: partition={}, offset={}", 
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
                } else {
                    log.error("❌ Kafka-ya göndərmə uğursuz: {}", ex.getMessage());
                }
            });
            
        } catch (Exception e) {
            log.error("❌ Kafka producer xətası: {}", e.getMessage(), e);
        }
    }
}
