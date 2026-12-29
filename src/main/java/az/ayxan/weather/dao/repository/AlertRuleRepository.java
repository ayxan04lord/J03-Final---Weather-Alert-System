package az.ayxan.weather.dao.repository;

import az.ayxan.weather.dao.entity.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {

    List<AlertRule> findAllByActiveTrue();

    List<AlertRule> findAllBySavedCityId(Long savedCityId);
}