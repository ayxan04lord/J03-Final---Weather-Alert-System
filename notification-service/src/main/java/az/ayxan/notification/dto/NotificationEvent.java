package az.ayxan.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEvent {
    private String eventId;
    private String eventType;
    private String recipient;
    private String subject;
    private String message;
    private String cityName;
    private String conditionType;
    private Double actualValue;
    private Double thresholdValue;
    private LocalDateTime timestamp;
    private String status; // SENT, FAILED, PENDING
}
