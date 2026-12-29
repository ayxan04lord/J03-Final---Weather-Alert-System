package az.ayxan.weather.dto.response;

import az.ayxan.weather.dao.entity.ConditionType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRuleResponse {

    private Long id;
    private Long savedCityId;
    private String cityName;
    private ConditionType conditionType;
    private Double thresholdValue;
    private Boolean active;
    private LocalDateTime lastTriggeredAt;
    private LocalDateTime createdAt;
}