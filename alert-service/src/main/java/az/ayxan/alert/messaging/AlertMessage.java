package az.ayxan.alert.messaging;

import az.ayxan.alert.entity.ConditionType;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * RabbitMQ-ya göndərilən mesaj formatı
 *
 * Alert Service bu mesajı RabbitMQ-ya göndərir,
 * Notification Service onu oxuyub bildiriş göndərir.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertMessage implements Serializable {
    private Long alertLogId;
    private Long alertRuleId;
    private String cityName;
    private ConditionType conditionType;
    private Double thresholdValue;
    private Double recordedValue;
    private String message;
    private LocalDateTime triggeredAt;
}
