package az.ayxan.weather.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeatherAlertScheduler {

    private final AlertRuleService alertRuleService;

    @Scheduled(fixedDelayString = "${weather.scheduler.fixed-delay-ms:300000}")
    public void runScheduledWeatherRuleCheck() {
        log.info("Planlı hava xəbərdarlığı yoxlaması başladı...");
        int triggered = alertRuleService.evaluateActiveRules();
        log.info("Planlı yoxlama bitdi. İşə düşən qayda sayı: {}", triggered);
    }
}