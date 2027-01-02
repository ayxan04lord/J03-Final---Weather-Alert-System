package az.ayxan.alert.repository;

import az.ayxan.alert.entity.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {

    // Yalnız aktiv qaydaları gətir (Scheduler istifadə edir)
    List<AlertRule> findAllByActiveTrue();
}
