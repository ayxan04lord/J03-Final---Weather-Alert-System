package az.ayxan.weather.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedCityResponse {
    private Long id;
    private String cityName;
    private String countryCode;
    private LocalDateTime createdAt;
}
