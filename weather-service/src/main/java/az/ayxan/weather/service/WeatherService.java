package az.ayxan.weather.service;

import az.ayxan.weather.dto.ForecastResponse;
import az.ayxan.weather.dto.OpenForecastResponse;
import az.ayxan.weather.dto.OpenWeatherResponse;
import az.ayxan.weather.dto.WeatherResponse;
import az.ayxan.weather.dto.WeatherSnapshotResponse;
import az.ayxan.weather.entity.SavedCity;
import az.ayxan.weather.entity.WeatherSnapshot;
import az.ayxan.weather.repository.SavedCityRepository;
import az.ayxan.weather.repository.WeatherSnapshotRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeatherService {

    public static final String WEATHER_CACHE_NAME = "weatherCache";

    private final RestClient weatherRestClient;
    private final CacheManager cacheManager;
    private final ObjectMapper objectMapper;
    private final WeatherSnapshotRepository weatherSnapshotRepository;
    private final SavedCityRepository savedCityRepository;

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

        // Cache-den oxu (mudafeli: tip melumati olmayan kohna kayitlar da isleyir)
        if (cache != null) {
            WeatherResponse cached = readFromCache(cache, cacheKey);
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

        // Kalici persistance: snapshot-i bazaya yaz ve shehri avtomatik qeydiyyata al
        persistWeather(fresh);

        return fresh;
    }

    /**
     * API-den getirilen melumati bazaya yazir:
     * 1) weather_snapshots cedveline yeni snapshot
     * 2) saved_cities cedvelinde sheher yoxdursa avtomatik elave edilir
     */
    @Transactional
    protected void persistWeather(WeatherResponse fresh) {
        try {
            WeatherSnapshot snapshot = WeatherSnapshot.builder()
                    .cityName(fresh.getCityName())
                    .countryCode(fresh.getCountryCode())
                    .temperature(fresh.getTemperature())
                    .feelsLike(fresh.getFeelsLike())
                    .humidity(fresh.getHumidity())
                    .windSpeed(fresh.getWindSpeed())
                    .description(fresh.getDescription())
                    .fetchedAt(fresh.getFetchedAt() != null ? fresh.getFetchedAt() : LocalDateTime.now())
                    .build();
            weatherSnapshotRepository.save(snapshot);
            log.info("Snapshot bazaya yazildi: {} -> {}C", snapshot.getCityName(), snapshot.getTemperature());

            autoRegisterCity(fresh.getCityName(), fresh.getCountryCode());
        } catch (Exception ex) {
            // Persistance xeta requesti ugursuz elememelidi - cache/API cavabi yene qaytarilir
            log.error("Snapshot bazaya yazila bilmedi ({}): {}", fresh.getCityName(), ex.getMessage());
        }
    }

    /**
     * Sheheri saved_cities cedvelinde avtomatik qeydiyyata alir (duplikat yoxdursa).
     */
    private void autoRegisterCity(String cityName, String countryCode) {
        try {
            boolean exists = savedCityRepository.existsByCityNameIgnoreCase(cityName);
            if (!exists) {
                SavedCity city = SavedCity.builder()
                        .cityName(cityName)
                        .countryCode(countryCode)
                        .build();
                savedCityRepository.save(city);
                log.info("Sheher API-den getirilerek avtomatik bazaya elave edildi: {}", cityName);
            } else if (countryCode != null) {
                savedCityRepository.findByCityNameIgnoreCase(cityName)
                        .filter(c -> c.getCountryCode() == null)
                        .ifPresent(c -> {
                            c.setCountryCode(countryCode);
                            savedCityRepository.save(c);
                        });
            }
        } catch (Exception ex) {
            log.warn("Sheher avtomatik qeydiyyati alinmadi ({}): {}", cityName, ex.getMessage());
        }
    }

    /**
     * Shehrin bazadaki hava melumati tarixchesi.
     * Cache-de olmadigina baxmayaraq sheherin DB-da son yazilari qaytarir.
     */
    @Transactional(readOnly = true)
    public List<WeatherSnapshotResponse> getHistory(String cityName, int limit) {
        int effectiveLimit = (limit <= 0 || limit > 100) ? 20 : limit;
        List<WeatherSnapshot> snapshots = cityName == null || cityName.isBlank()
                ? weatherSnapshotRepository.findAllByOrderByFetchedAtDesc()
                : weatherSnapshotRepository.findByCityNameIgnoreCaseOrderByFetchedAtDesc(cityName.trim());

        return snapshots.stream()
                .limit(effectiveLimit)
                .map(this::toSnapshotResponse)
                .toList();
    }

    private WeatherSnapshotResponse toSnapshotResponse(WeatherSnapshot s) {
        return WeatherSnapshotResponse.builder()
                .id(s.getId())
                .cityName(s.getCityName())
                .countryCode(s.getCountryCode())
                .temperature(s.getTemperature())
                .feelsLike(s.getFeelsLike())
                .humidity(s.getHumidity())
                .windSpeed(s.getWindSpeed())
                .description(s.getDescription())
                .fetchedAt(s.getFetchedAt())
                .build();
    }

    /**
     * Cache-den WeatherResponse oxuyur; eger deyer map/JSON formadadirsa
     * ObjectMapper ile WeatherResponse-e cevirir (ClassCastException-in qarsisini alir).
     */
    private WeatherResponse readFromCache(Cache cache, String cacheKey) {
        try {
            Cache.ValueWrapper wrapper = cache.get(cacheKey);
            if (wrapper == null || wrapper.get() == null) {
                return null;
            }
            Object raw = wrapper.get();
            if (raw instanceof WeatherResponse) {
                return (WeatherResponse) raw;
            }
            return objectMapper.convertValue(raw, WeatherResponse.class);
        } catch (Exception ex) {
            // Kohne/zehif kayit varsa cache-i temizle ve yeniden API-den getir
            log.warn("Cache oxu xetasi ({}): {} - cache evict edilir", cacheKey, ex.getMessage());
            try {
                cache.evict(cacheKey);
            } catch (Exception ignore) { }
            return null;
        }
    }

    /**
     * 5 gunluk havalik proqnozu gunluk sekilde aqreqasiya ederek qaytarir.
     * Menbe: OpenWeatherMap /forecast (3 saatliq noqteler).
     */
    public ForecastResponse getForecast(String cityName) {
        try {
            OpenForecastResponse api = weatherRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/forecast")
                            .queryParam("q", cityName.trim())
                            .queryParam("appid", apiKey)
                            .queryParam("units", units)
                            .queryParam("lang", lang)
                            .build())
                    .retrieve()
                    .body(OpenForecastResponse.class);

            if (api == null || api.getList() == null || api.getList().isEmpty()) {
                throw new RuntimeException("Proqnoz məlumatı boş qayıtdı: " + cityName);
            }

            Map<LocalDate, List<OpenForecastResponse.ForecastItem>> grouped =
                    api.getList().stream()
                            .filter(i -> i.getDtTxt() != null && i.getMain() != null)
                            .collect(Collectors.groupingBy(
                                    i -> LocalDate.parse(i.getDtTxt().substring(0, 10)),
                                    LinkedHashMap::new,
                                    Collectors.toList()));

            List<ForecastResponse.ForecastDay> days = new ArrayList<>();
            for (var entry : grouped.entrySet()) {
                List<OpenForecastResponse.ForecastItem> items = entry.getValue();

                Double min = items.stream()
                        .map(i -> i.getMain().getTempMin() != null ? i.getMain().getTempMin() : i.getMain().getTemp())
                        .filter(Objects::nonNull)
                        .min(Double::compareTo).orElse(null);

                Double max = items.stream()
                        .map(i -> i.getMain().getTempMax() != null ? i.getMain().getTempMax() : i.getMain().getTemp())
                        .filter(Objects::nonNull)
                        .max(Double::compareTo).orElse(null);

                Integer humidity = (int) Math.round(items.stream()
                        .filter(i -> i.getMain().getHumidity() != null)
                        .mapToInt(i -> i.getMain().getHumidity())
                        .average().orElse(0));

                Double wind = items.stream()
                        .filter(i -> i.getWind() != null && i.getWind().getSpeed() != null)
                        .mapToDouble(i -> i.getWind().getSpeed())
                        .average().orElse(0.0);

                // gunun tesviri: gunorta (12:00) noqtesi, yoxdusa birinci noqte
                String description = items.stream()
                        .filter(i -> i.getDtTxt().contains("12:00:00"))
                        .map(i -> descriptionOf(i))
                        .findFirst()
                        .orElse(descriptionOf(items.get(items.size() / 2)));

                days.add(ForecastResponse.ForecastDay.builder()
                        .date(entry.getKey())
                        .tempMin(min)
                        .tempMax(max)
                        .humidity(humidity)
                        .windSpeed(Math.round(wind * 10.0) / 10.0)
                        .description(description)
                        .build());
            }

            return ForecastResponse.builder()
                    .cityName(api.getCity() != null && api.getCity().getName() != null
                            ? api.getCity().getName() : cityName.trim())
                    .countryCode(api.getCity() != null ? api.getCity().getCountry() : null)
                    .days(days)
                    .build();

        } catch (RestClientException ex) {
            log.error("OpenWeather forecast xətası ({}): {}", cityName, ex.getMessage());
            throw new RuntimeException("Proqnoz məlumatı alınamadı: " + cityName, ex);
        }
    }

    private String descriptionOf(OpenForecastResponse.ForecastItem item) {
        return (item.getWeather() != null && !item.getWeather().isEmpty()
                && item.getWeather().get(0).getDescription() != null)
                ? item.getWeather().get(0).getDescription()
                : "Məlumat yoxdur";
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
