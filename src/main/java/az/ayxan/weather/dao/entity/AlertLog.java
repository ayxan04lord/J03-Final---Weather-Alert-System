package az.ayxan.weather.dao.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alert_rule_id", nullable = false)
    private AlertRule alertRule;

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