package az.ayxan.weather.service;

import az.ayxan.weather.dto.OpenWeatherResponse;
import az.ayxan.weather.dto.WeatherResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeatherService {

    public static final String WEATHER_CACHE_NAME = "weatherCache";

    private final RestClient weatherRestClient;
    private final CacheManager cacheManager;

    @Value("${weather.api.api-key}")
    private String apiKey;

    @Value("${weather.api.units:metric}")
    private String units;

    @Value("${weather.api.lang:az}")
    private String lang;

    /**
     * Şəhər üçün hava məlumatını qaytarır.
     * Əvvəlcə Redis cache-ə baxır, tapılmasa OpenWeather API-dən gətirir.
     */
    public WeatherResponse getCurrentWeather(String cityName) {
        String cacheKey = normalizeCityKey(cityName);
        Cache cache = cacheManager.getCache(WEATHER_CACHE_NAME);

        // Cache-dən oxu
        if (cache != null) {
            WeatherResponse cached = cache.get(cacheKey, WeatherResponse.class);
            if (cached != null) {
                log.debug("Cache HIT: {}", cacheKey);
                return WeatherResponse.builder()
                        .cityName(cached.getCityName())
                        .countryCode(cached.getCountryCode())
                        .temperature(cached.getTemperature())
                        .feelsLike(cached.getFeelsLike())
                        .humidity(cached.getHumidity())
                        .windSpeed(cached.getWindSpeed())
                        .description(cached.getDescription())
                        .fromCache(true)
                        .fetchedAt(cached.getFetchedAt())
                        .build();
            }
        }

        // API-dən gətir
        WeatherResponse fresh = fetchFromApi(cityName);

        // Cache-ə yaz
        if (cache != null) {
            cache.put(cacheKey, fresh);
            log.debug("Cache WRITE: {}", cacheKey);
        }

        return fresh;
    }

    /**
     * Şəhərin cache-ini silir
     */
    public void evictCache(String cityName) {
        Cache cache = cacheManager.getCache(WEATHER_CACHE_NAME);
        if (cache != null) {
            cache.evict(normalizeCityKey(cityName));
            log.info("Cache evicted: {}", cityName);
        }
    }

    /**
     * OpenWeatherMap API-dən hava məlumatını gətirir
     */
    private WeatherResponse fetchFromApi(String cityName) {
        try {
            OpenWeatherResponse api = weatherRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/weather")
                            .queryParam("q", cityName.trim())
                            .queryParam("appid", apiKey)
                            .queryParam("units", units)
                            .queryParam("lang", lang)
                            .build())
                    .retrieve()
                    .body(OpenWeatherResponse.class);

            if (api == null || api.getMain() == null) {
                throw new RuntimeException("OpenWeather API boş cavab qaytardı: " + cityName);
            }

            String description = (api.getWeather() != null && !api.getWeather().isEmpty())
                    ? api.getWeather().get(0).getDescription()
                    : "Məlumat yoxdur";

            return WeatherResponse.builder()
                    .cityName(api.getName() != null ? api.getName() : cityName)
                    .countryCode(api.getSys() != null ? api.getSys().getCountry() : null)
                    .temperature(api.getMain().getTemp())
                    .feelsLike(api.getMain().getFeelsLike())
                    .humidity(api.getMain().getHumidity())
                    .windSpeed(api.getWind() != null ? api.getWind().getSpeed() : 0.0)
                    .description(description)
                    .fromCache(false)
                    .fetchedAt(LocalDateTime.now())
                    .build();

        } catch (RestClientException ex) {
            log.error("OpenWeather API xətası ({}): {}", cityName, ex.getMessage());
            throw new RuntimeException("Hava məlumatı alınamadı: " + cityName, ex);
        }
    }

    private String normalizeCityKey(String cityName) {
        return cityName.trim().toLowerCase(Locale.ROOT);
    }
}
