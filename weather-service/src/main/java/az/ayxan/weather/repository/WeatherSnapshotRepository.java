package az.ayxan.weather.repository;

import az.ayxan.weather.entity.WeatherSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WeatherSnapshotRepository extends JpaRepository<WeatherSnapshot, Long> {

    /** Şəhərin ən son snapshot-i (cacheden qaytarilma halları üçün) */
    Optional<WeatherSnapshot> findTopByCityNameIgnoreCaseOrderByFetchedAtDesc(String cityName);

    /** Şəhərin snapshot tarixçəsi (limit Java tərəfdə tətbiq olunur) */
    List<WeatherSnapshot> findByCityNameIgnoreCaseOrderByFetchedAtDesc(String cityName);

    /** Bütün şəhərlərin son snapshot-ləri üçün hamısı */
    List<WeatherSnapshot> findAllByOrderByFetchedAtDesc();
}
