package az.ayxan.notification.consumer;

import az.ayxan.notification.dto.NotificationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class KafkaNotificationConsumer {

    @KafkaListener(
        topics = "${notification.kafka.topics.weather-alerts:weather-alerts-topic}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeNotificationEvent(
            @Payload NotificationEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        try {
            log.info("🎯 Kafka-dan event alındı: partition={}, offset={}, eventId={}", 
                partition, offset, event.getEventId());
            log.info("📊 Event detalları: type={}, city={}, status={}", 
                event.getEventType(), event.getCityName(), event.getStatus());
            
            // TODO: Store in database, send to analytics, etc.
            // For now just log
            
        } catch (Exception e) {
            log.error("❌ Kafka event-ni emal edərkən xəta: {}", e.getMessage(), e);
        }
    }
}
