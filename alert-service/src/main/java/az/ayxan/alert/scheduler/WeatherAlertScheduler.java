package az.ayxan.alert.scheduler;

import az.ayxan.alert.service.AlertRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Weather Alert Scheduler
 *
 * Hər 5 dəqiqədə (300000ms) bir bütün aktiv qaydaları yoxlayır.
 * fixedDelayString - əvvəlki işin bitməsindən sonra gözləyir.
 * Bu o deməkdir ki, iş 2 dəq çəksə, növbəti iş 5+2=7 dəqiqədə başlayır.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class WeatherAlertScheduler {

    private final AlertRuleService alertRuleService;

    @Scheduled(fixedDelayString = "${alert.scheduler.fixed-delay-ms:300000}")
    public void runScheduledCheck() {
        log.info("🕐 Planlı yoxlama başladı...");
        int triggered = alertRuleService.evaluateActiveRules();
        log.info("✅ Planlı yoxlama bitdi. Tetiklənən qayda sayı: {}", triggered);
    }
}
