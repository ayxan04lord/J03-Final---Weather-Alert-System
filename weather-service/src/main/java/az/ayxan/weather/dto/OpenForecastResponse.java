package az.ayxan.weather.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * OpenWeatherMap /forecast (5 gun / 3 saatliq) cavabi ucun DTO.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenForecastResponse {

    private CityInfo city;
    private List<ForecastItem> list;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CityInfo {
        private String name;
        private String country;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ForecastItem {
        @JsonProperty("dt_txt")
        private String dtTxt;
        private ItemMain main;
        private List<ItemWeather> weather;
        private ItemWind wind;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ItemMain {
        private Double temp;
        @JsonProperty("temp_min")
        private Double tempMin;
        @JsonProperty("temp_max")
        private Double tempMax;
        private Integer humidity;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ItemWeather {
        private String description;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ItemWind {
        private Double speed;
    }
}
