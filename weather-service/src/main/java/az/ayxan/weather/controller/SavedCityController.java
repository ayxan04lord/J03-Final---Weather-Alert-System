package az.ayxan.weather.controller;

import az.ayxan.weather.dto.SavedCityRequest;
import az.ayxan.weather.dto.SavedCityResponse;
import az.ayxan.weather.service.SavedCityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cities")
@RequiredArgsConstructor
@Tag(name = "Saved Cities", description = "Saxlanılmış şəhərlər endpoint-ləri")
public class SavedCityController {

    private final SavedCityService savedCityService;

    @PostMapping
    @Operation(summary = "Yeni şəhər əlavə et")
    public ResponseEntity<SavedCityResponse> addCity(@Valid @RequestBody SavedCityRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCityService.addCity(request));
    }

    @GetMapping
    @Operation(summary = "Bütün saxlanılmış şəhərləri göstər")
    public ResponseEntity<List<SavedCityResponse>> getAllCities() {
        return ResponseEntity.ok(savedCityService.getAllCities());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Şəhəri sil")
    public ResponseEntity<Void> deleteCity(@PathVariable Long id) {
        savedCityService.deleteCity(id);
        return ResponseEntity.noContent().build();
    }
}
