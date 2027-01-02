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
public class WeatherAlertMessage {
    private Long alertRuleId;
    private String cityName;
    private String conditionType;
    private Double thresholdValue;
    private Double actualValue;
    private String message;
    private LocalDateTime triggeredAt;
}
