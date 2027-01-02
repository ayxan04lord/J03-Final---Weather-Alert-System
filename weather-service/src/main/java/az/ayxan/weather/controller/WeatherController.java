package az.ayxan.weather.controller;

import az.ayxan.weather.dto.ForecastResponse;
import az.ayxan.weather.dto.WeatherResponse;
import az.ayxan.weather.dto.WeatherSnapshotResponse;
import az.ayxan.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
     * 5 gunluk havalik proqnoz.
     * GET /api/v1/weather/forecast?city=Baku
     */
    @GetMapping("/forecast")
    @Operation(summary = "Şəhər üçün 5 günlük proqnoz (günlük aqreqasiya)")
    public ResponseEntity<ForecastResponse> getForecast(@RequestParam String city) {
        return ResponseEntity.ok(weatherService.getForecast(city));
    }

    /**
     * Bazadan hava melumati tarixchesi.
     * GET /api/v1/weather/history?city=Baku&limit=20
     * city verilmese butun sheherlerin yazilari qayidir.
     */
    @GetMapping("/history")
    @Operation(summary = "Bazada saxlanan hava məlumatlarının tarixçəsi")
    public ResponseEntity<List<WeatherSnapshotResponse>> getHistory(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(weatherService.getHistory(city, limit));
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
