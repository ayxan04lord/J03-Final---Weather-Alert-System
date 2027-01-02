package az.ayxan.weather.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeatherSnapshotResponse {
    private Long id;
    private String cityName;
    private String countryCode;
    private Double temperature;
    private Double feelsLike;
    private Integer humidity;
    private Double windSpeed;
    private String description;
    private LocalDateTime fetchedAt;
}
