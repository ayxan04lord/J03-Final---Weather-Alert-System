package az.ayxan.weather.dto.request;

import az.ayxan.weather.dao.entity.ConditionType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRuleUpdateRequest {

    @NotNull(message = "Şərt növü (conditionType) mütləqdir")
    private ConditionType conditionType;

    @NotNull(message = "Hədd dəyəri (thresholdValue) mütləqdir")
    private Double thresholdValue;

    @NotNull(message = "Aktivlik statusu (active) mütləqdir")
    private Boolean active;
}