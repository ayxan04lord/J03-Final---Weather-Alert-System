package az.ayxan.weather.dto.request;

import az.ayxan.weather.dao.entity.ConditionType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRuleRequest {

    @NotNull(message = "Şəhər ID-si mütləqdir")
    private Long savedCityId;

    @NotNull(message = "Şərt növü (conditionType) mütləqdir")
    private ConditionType conditionType;

    @NotNull(message = "Hədd dəyəri (thresholdValue) mütləqdir")
    private Double thresholdValue;

    private Boolean active;
}