package az.ayxan.weather.dao.repository;

import az.ayxan.weather.dao.entity.SavedCity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SavedCityRepository extends JpaRepository<SavedCity, Long> {

    Optional<SavedCity> findByCityNameIgnoreCase(String cityName);

    boolean existsByCityNameIgnoreCase(String cityName);
}