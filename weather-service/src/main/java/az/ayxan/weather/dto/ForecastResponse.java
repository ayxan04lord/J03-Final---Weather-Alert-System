package az.ayxan.weather.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 5 gunluk gunluk aqreqasiya olunmus proqnoz cavabi.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ForecastResponse {
    private String cityName;
    private String countryCode;
    private List<ForecastDay> days;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ForecastDay {
        private LocalDate date;
        private Double tempMin;
        private Double tempMax;
        private Integer humidity;
        private Double windSpeed;
        private String description;
    }
}
