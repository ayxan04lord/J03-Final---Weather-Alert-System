package az.ayxan.weather.service;

import az.ayxan.weather.dao.entity.ConditionType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeatherAlertMessage {

    private Long alertLogId;
    private Long alertRuleId;
    private String cityName;
    private ConditionType conditionType;
    private Double thresholdValue;
    private Double recordedValue;
    private String message;
    private LocalDateTime triggeredAt;
}