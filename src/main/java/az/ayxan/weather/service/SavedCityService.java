package az.ayxan.weather.service;

import az.ayxan.weather.dao.entity.SavedCity;
import az.ayxan.weather.dao.repository.SavedCityRepository;
import az.ayxan.weather.dto.request.SavedCityRequest;
import az.ayxan.weather.dto.response.SavedCityResponse;
import az.ayxan.weather.exception.DuplicateResourceException;
import az.ayxan.weather.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SavedCityService {

    private final SavedCityRepository savedCityRepository;
    private final WeatherService weatherService;

    @Transactional
    public SavedCityResponse createCity(SavedCityRequest request) {
        String normalizedName = request.getCityName().trim();
        if (savedCityRepository.existsByCityNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Bu şəhər artıq siyahıda mövcuddur: " + normalizedName);
        }

        SavedCity savedCity = SavedCity.builder()
                .cityName(normalizedName)
                .countryCode(request.getCountryCode() != null ? request.getCountryCode().trim().toUpperCase() : null)
                .build();

        SavedCity persisted = savedCityRepository.save(savedCity);
        return toResponse(persisted);
    }

    public List<SavedCityResponse> getAllCities() {
        return savedCityRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public SavedCity getCityEntityById(Long id) {
        return savedCityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Şəhər tapılmadı, ID: " + id));
    }

    @Transactional
    public void deleteCity(Long id) {
        SavedCity city = getCityEntityById(id);
        weatherService.evictCityCache(city.getCityName());
        savedCityRepository.delete(city);
    }

    private SavedCityResponse toResponse(SavedCity city) {
        return SavedCityResponse.builder()
                .id(city.getId())
                .cityName(city.getCityName())
                .countryCode(city.getCountryCode())
                .createdAt(city.getCreatedAt())
                .build();
    }
}