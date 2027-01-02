package az.ayxan.alert.dto;

import az.ayxan.alert.entity.ConditionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AlertRuleRequest {

    @NotBlank(message = "Şəhər adı boş ola bilməz")
    private String cityName;

    @NotNull(message = "Şərt növü boş ola bilməz")
    private ConditionType conditionType;

    @NotNull(message = "Hədd dəyəri boş ola bilməz")
    private Double thresholdValue;

    private Boolean active = true;
}
