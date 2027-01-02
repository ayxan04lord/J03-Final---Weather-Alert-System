package az.ayxan.alert.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * AlertLog Entity - Tetiklənmiş xəbərdarlıqların tarixi
 *
 * Hər dəfə bir qayda tetiklənəndə bu cədvələ yeni sətir yazılır.
 *
 * alertRuleId   - hansı qaydanın tetikləndiyi
 * cityName      - hansı şəhər
 * recordedValue - həmin anda ölçülən dəyər (məs: 37.5°C)
 * message       - insan oxuya bilən mesaj
 * sentToQueue   - RabbitMQ-ya göndərilib-göndərilməyib
 * triggeredAt   - nə vaxt tetiklənib
 */
@Entity
@Table(name = "alert_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long alertRuleId;

    @Column(nullable = false, length = 100)
    private String cityName;

    @Column(nullable = false)
    private Double recordedValue;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false)
    private Boolean sentToQueue;

    @Column(nullable = false, updatable = false)
    private LocalDateTime triggeredAt;

    @PrePersist
    protected void onCreate() {
        this.triggeredAt = LocalDateTime.now();
        if (this.sentToQueue == null) {
            this.sentToQueue = false;
        }
    }
}
