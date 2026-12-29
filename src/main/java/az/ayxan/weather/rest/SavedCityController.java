package az.ayxan.weather.rest;

import az.ayxan.weather.dto.request.SavedCityRequest;
import az.ayxan.weather.dto.response.SavedCityResponse;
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
@Tag(name = "Saved Cities", description = "İzlənilən şəhərlərin idarə edilməsi")
public class SavedCityController {

    private final SavedCityService savedCityService;

    @PostMapping
    @Operation(summary = "Yeni izlənilən şəhər əlavə et")
    public ResponseEntity<SavedCityResponse> createCity(@Valid @RequestBody SavedCityRequest request) {
        SavedCityResponse response = savedCityService.createCity(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Bütün izlənilən şəhərləri gətir")
    public ResponseEntity<List<SavedCityResponse>> getAllCities() {
        return ResponseEntity.ok(savedCityService.getAllCities());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Şəhəri ID-yə görə sil")
    public ResponseEntity<Void> deleteCity(@PathVariable Long id) {
        savedCityService.deleteCity(id);
        return ResponseEntity.noContent().build();
    }
}