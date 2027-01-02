package az.ayxan.alert.client;

import az.ayxan.alert.dto.WeatherResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Weather Service ilə kommunikasiya üçün Feign Client
 *
 * @FeignClient(name = "weather-service") - Eureka-dan WEATHER-SERVICE adlı
 * servisi tapır və ona HTTP sorğu göndərir.
 *
 * Biz sadəcə interface yazırıq, Spring Cloud Feign avtomatik
 * HTTP client yaradır. Manual RestTemplate yazmağa ehtiyac yoxdur!
 *
 * İş prinsipi:
 *   alertService.getWeather("Baku")
 *       ↓ (Feign avtomatik)
 *   GET http://WEATHER-SERVICE/api/v1/weather?city=Baku
 *       ↓ (Eureka weather-service-nin ünvanını tapır)
 *   GET http://localhost:8082/api/v1/weather?city=Baku
 */
@FeignClient(name = "weather-service")
public interface WeatherServiceClient {

    @GetMapping("/api/v1/weather")
    WeatherResponse getWeather(@RequestParam("city") String city);
}
