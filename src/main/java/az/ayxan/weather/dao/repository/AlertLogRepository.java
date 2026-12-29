package az.ayxan.weather.dao.repository;

import az.ayxan.weather.dao.entity.AlertLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertLogRepository extends JpaRepository<AlertLog, Long> {

    List<AlertLog> findAllByOrderByTriggeredAtDesc();

    List<AlertLog> findAllByCityNameIgnoreCaseOrderByTriggeredAtDesc(String cityName);
}