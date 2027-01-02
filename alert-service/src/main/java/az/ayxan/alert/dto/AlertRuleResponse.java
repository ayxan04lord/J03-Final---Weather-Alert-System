package az.ayxan.alert.dto;

import az.ayxan.alert.entity.ConditionType;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRuleResponse {
    private Long id;
    private String cityName;
    private ConditionType conditionType;
    private Double thresholdValue;
    private Boolean active;
    private LocalDateTime lastTriggeredAt;
    private LocalDateTime createdAt;
}
