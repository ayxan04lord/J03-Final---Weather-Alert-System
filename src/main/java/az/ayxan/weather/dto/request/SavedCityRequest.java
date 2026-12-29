package az.ayxan.weather.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedCityRequest {

    @NotBlank(message = "Şəhər adı boş ola bilməz")
    @Size(max = 100, message = "Şəhər adı maksimum 100 simvol ola bilər")
    private String cityName;

    @Size(max = 10, message = "Ölkə kodu maksimum 10 simvol ola bilər")
    private String countryCode;
}