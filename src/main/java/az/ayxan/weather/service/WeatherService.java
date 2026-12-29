package az.ayxan.weather.service;

import az.ayxan.weather.dto.response.WeatherResponse;
import az.ayxan.weather.exception.ExternalWeatherApiException;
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

    public WeatherResponse getCurrentWeather(String cityName) {
        String normalizedKey = normalizeCityKey(cityName);
        Cache cache = cacheManager.getCache(WEATHER_CACHE_NAME);

        if (cache != null) {
            WeatherResponse cached = cache.get(normalizedKey, WeatherResponse.class);
            if (cached != null) {
                log.debug("Hava məlumatı Redis cache-dən oxundu: {}", normalizedKey);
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

        WeatherResponse freshResponse = fetchFromOpenWeather(cityName);

        if (cache != null) {
            cache.put(normalizedKey, freshResponse);
            log.debug("Hava məlumatı Redis cache-ə yazıldı: {}", normalizedKey);
        }

        return freshResponse;
    }

    public void evictCityCache(String cityName) {
        Cache cache = cacheManager.getCache(WEATHER_CACHE_NAME);
        if (cache != null) {
            cache.evict(normalizeCityKey(cityName));
        }
    }

    private WeatherResponse fetchFromOpenWeather(String cityName) {
        try {
            OpenWeatherResponse apiResponse = weatherRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/weather")
                            .queryParam("q", cityName.trim())
                            .queryParam("appid", apiKey)
                            .queryParam("units", units)
                            .queryParam("lang", lang)
                            .build())
                    .retrieve()
                    .body(OpenWeatherResponse.class);

            if (apiResponse == null || apiResponse.getMain() == null) {
                throw new ExternalWeatherApiException("Xarici hava servisindən boş və ya natamam cavab qayıtdı: " + cityName);
            }

            String description = (apiResponse.getWeather() != null && !apiResponse.getWeather().isEmpty())
                    ? apiResponse.getWeather().get(0).getDescription()
                    : "Məlumat yoxdur";

            String country = apiResponse.getSys() != null ? apiResponse.getSys().getCountry() : null;
            Double windSpeed = apiResponse.getWind() != null ? apiResponse.getWind().getSpeed() : 0.0;

            return WeatherResponse.builder()
                    .cityName(apiResponse.getName() != null ? apiResponse.getName() : cityName.trim())
                    .countryCode(country)
                    .temperature(apiResponse.getMain().getTemp())
                    .feelsLike(apiResponse.getMain().getFeelsLike())
                    .humidity(apiResponse.getMain().getHumidity())
                    .windSpeed(windSpeed)
                    .description(description)
                    .fromCache(false)
                    .fetchedAt(LocalDateTime.now())
                    .build();
        } catch (RestClientException ex) {
            log.error("OpenWeatherMap API xətası ({}): {}", cityName, ex.getMessage());
            throw new ExternalWeatherApiException("Hava məlumatını xarici servisdən almaq mümkün olmadı: " + cityName, ex);
        }
    }

    private String normalizeCityKey(String cityName) {
        return cityName.trim().toLowerCase(Locale.ROOT);
    }
}