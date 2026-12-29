package az.ayxan.weather.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertLogResponse {

    private Long id;
    private Long alertRuleId;
    private String cityName;
    private Double recordedValue;
    private String message;
    private Boolean sentToQueue;
    private LocalDateTime triggeredAt;
}