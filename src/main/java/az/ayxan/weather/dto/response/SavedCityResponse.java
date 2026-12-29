package az.ayxan.weather.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedCityResponse {

    private Long id;
    private String cityName;
    private String countryCode;
    private LocalDateTime createdAt;
}