package az.ayxan.weather.service;

import az.ayxan.weather.dto.SavedCityRequest;
import az.ayxan.weather.dto.SavedCityResponse;
import az.ayxan.weather.entity.SavedCity;
import az.ayxan.weather.repository.SavedCityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class SavedCityService {

    private final SavedCityRepository savedCityRepository;

    @Transactional
    public SavedCityResponse addCity(SavedCityRequest request) {
        if (savedCityRepository.existsByCityNameIgnoreCase(request.getCityName())) {
            throw new IllegalArgumentException("Bu şəhər artıq əlavə edilib: " + request.getCityName());
        }

        SavedCity city = SavedCity.builder()
                .cityName(request.getCityName().trim())
                .build();

        SavedCity saved = savedCityRepository.save(city);
        log.info("Şəhər əlavə edildi: {}", saved.getCityName());

        return toResponse(saved);
    }

    public List<SavedCityResponse> getAllCities() {
        return savedCityRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public SavedCity getCityById(Long id) {
        return savedCityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Şəhər tapılmadı, ID: " + id));
    }

    @Transactional
    public void deleteCity(Long id) {
        SavedCity city = getCityById(id);
        savedCityRepository.delete(city);
        log.info("Şəhər silindi: {}", city.getCityName());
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
