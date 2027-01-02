package az.ayxan.notification.consumer;

import az.ayxan.notification.dto.NotificationEvent;
import az.ayxan.notification.dto.WeatherAlertMessage;
import az.ayxan.notification.producer.KafkaNotificationProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class RabbitMqAlertConsumer {

    private final KafkaNotificationProducer kafkaProducer;
    private final ObjectMapper objectMapper;

    @RabbitListener(queuesToDeclare = @Queue(name = "weather.alert.queue", durable = "true"))
    public void consumeWeatherAlert(String message) {
        try {
            log.info("📨 RabbitMQ-dan mesaj alındı: {}", message);
            
            // Parse incoming alert message
            WeatherAlertMessage alertMessage = objectMapper.readValue(message, WeatherAlertMessage.class);
            
            // Create notification event for Kafka
            NotificationEvent event = NotificationEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType("WEATHER_ALERT")
                    .recipient("user@example.com") // TODO: Get from user preferences
                    .subject(String.format("🌦️ Hava Xəbərdarlığı: %s", alertMessage.getCityName()))
                    .message(alertMessage.getMessage())
                    .cityName(alertMessage.getCityName())
                    .conditionType(alertMessage.getConditionType())
                    .actualValue(alertMessage.getActualValue())
                    .thresholdValue(alertMessage.getThresholdValue())
                    .timestamp(LocalDateTime.now())
                    .status("PENDING")
                    .build();
            
            // Process notification
            processNotification(event);
            
            // Send to Kafka for further processing/analytics
            kafkaProducer.sendNotificationEvent(event);
            
        } catch (Exception e) {
            log.error("❌ RabbitMQ mesajını emal edərkən xəta: {}", e.getMessage(), e);
        }
    }

    private void processNotification(NotificationEvent event) {
        try {
            log.info("📧 Bildiriş göndərilir: {} -> {}", event.getSubject(), event.getRecipient());
            log.info("📄 Mesaj: {}", event.getMessage());
            
            // TODO: Implement actual notification sending
            // - Email via SMTP
            // - SMS via Twilio/etc
            // - Push notification
            // - Telegram bot
            
            // For now, just log
            log.info("✅ Bildiriş uğurla göndərildi (console simulation)");
            event.setStatus("SENT");
            
        } catch (Exception e) {
            log.error("❌ Bildiriş göndərilərkən xəta: {}", e.getMessage());
            event.setStatus("FAILED");
        }
    }
}
