package az.ayxan.weather.controller;

import az.ayxan.weather.dto.WeatherResponse;
import az.ayxan.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/weather")
@RequiredArgsConstructor
@Tag(name = "Weather", description = "Hava məlumatı endpoint-ləri")
public class WeatherController {

    private final WeatherService weatherService;

    /**
     * Şəhər üçün hava məlumatı
     * GET /api/v1/weather?city=Baku
     */
    @GetMapping
    @Operation(summary = "Şəhər üçün hazırki hava məlumatını göstər")
    public ResponseEntity<WeatherResponse> getCurrentWeather(@RequestParam String city) {
        return ResponseEntity.ok(weatherService.getCurrentWeather(city));
    }

    /**
     * Şəhərin cache-ini sil
     * DELETE /api/v1/weather/cache?city=Baku
     */
    @DeleteMapping("/cache")
    @Operation(summary = "Şəhərin cache məlumatını sil")
    public ResponseEntity<String> evictCache(@RequestParam String city) {
        weatherService.evictCache(city);
        return ResponseEntity.ok(city + " şəhərinin cache-i silindi");
    }
}
