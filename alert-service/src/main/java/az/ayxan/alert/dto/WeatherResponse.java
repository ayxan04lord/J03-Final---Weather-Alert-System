package az.ayxan.alert.dto;

import lombok.Data;

/**
 * Weather Service-dən Feign Client vasitəsilə alınan hava məlumatı DTO-su
 */
@Data
public class WeatherResponse {
    private String cityName;
    private String countryCode;
    private Double temperature;
    private Double feelsLike;
    private Integer humidity;
    private Double windSpeed;
    private String description;
    private Boolean fromCache;
}
