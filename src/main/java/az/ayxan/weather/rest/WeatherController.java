package az.ayxan.weather.rest;

import az.ayxan.weather.dto.response.WeatherResponse;
import az.ayxan.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/weather")
@RequiredArgsConstructor
@Validated
@Tag(name = "Weather", description = "Canlı hava məlumatı və Redis cache idarəetməsi")
public class WeatherController {

    private final WeatherService weatherService;

    @GetMapping
    @Operation(summary = "Şəhər adına görə cari hava məlumatını gətir")
    public ResponseEntity<WeatherResponse> getCurrentWeather(
            @RequestParam @NotBlank(message = "Şəhər adı boş ola bilməz") String city
    ) {
        return ResponseEntity.ok(weatherService.getCurrentWeather(city));
    }

    @DeleteMapping("/cache")
    @Operation(summary = "Müəyyən şəhər üçün Redis cache-ni təmizlə")
    public ResponseEntity<Void> evictCityCache(
            @RequestParam @NotBlank(message = "Şəhər adı boş ola bilməz") String city
    ) {
        weatherService.evictCityCache(city);
        return ResponseEntity.noContent().build();
    }
}