package az.ayxan.alert.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * AlertRule Entity - Hava xəbərdarlığı qaydası
 *
 * Nümunə: "Bakı şəhərində temperatur 35°C-dən yuxarı olarsa xəbərdarlıq et"
 *
 * cityName       - hansı şəhər izlənilir
 * conditionType  - hansı şərt (TEMPERATURE_ABOVE, BELOW, WIND_SPEED_ABOVE)
 * thresholdValue - hədd dəyəri (məs: 35.0)
 * active         - qayda aktiv/deaktivdir
 * lastTriggeredAt - son dəfə nə vaxt tetiklənib
 */
@Entity
@Table(name = "alert_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String cityName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ConditionType conditionType;

    @Column(nullable = false)
    private Double thresholdValue;

    @Column(nullable = false)
    private Boolean active;

    private LocalDateTime lastTriggeredAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.active == null) {
            this.active = true;
        }
    }
}
