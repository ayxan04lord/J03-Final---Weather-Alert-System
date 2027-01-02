package az.ayxan.alert.repository;

import az.ayxan.alert.entity.AlertLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertLogRepository extends JpaRepository<AlertLog, Long> {

    // Şəhər adına görə log-ları gətir (yenidən eskiyə)
    List<AlertLog> findAllByCityNameIgnoreCaseOrderByTriggeredAtDesc(String cityName);

    // Bütün log-ları yenidən eskiyə sırala
    List<AlertLog> findAllByOrderByTriggeredAtDesc();
}
