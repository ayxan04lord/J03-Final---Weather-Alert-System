package az.ayxan.weather.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SavedCityRequest {

    @NotBlank(message = "Şəhər adı boş ola bilməz")
    private String cityName;
}
