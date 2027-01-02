package az.ayxan.alert.service;

import az.ayxan.alert.client.WeatherServiceClient;
import az.ayxan.alert.dto.AlertLogResponse;
import az.ayxan.alert.dto.AlertRuleRequest;
import az.ayxan.alert.dto.AlertRuleResponse;
import az.ayxan.alert.dto.WeatherResponse;
import az.ayxan.alert.entity.AlertLog;
import az.ayxan.alert.entity.AlertRule;
import az.ayxan.alert.entity.ConditionType;
import az.ayxan.alert.messaging.AlertMessage;
import az.ayxan.alert.repository.AlertLogRepository;
import az.ayxan.alert.repository.AlertRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AlertRuleService {

    private final AlertRuleRepository alertRuleRepository;
    private final AlertLogRepository alertLogRepository;
    private final WeatherServiceClient weatherServiceClient;
    private final RabbitTemplate rabbitTemplate;

    @Value("${alert.rabbitmq.exchange}")
    private String exchange;

    @Value("${alert.rabbitmq.routing-key}")
    private String routingKey;

    // ─── CRUD ────────────────────────────────────────────────────────────────

    @Transactional
    public AlertRuleResponse createRule(AlertRuleRequest request) {
        AlertRule rule = AlertRule.builder()
                .cityName(request.getCityName().trim())
                .conditionType(request.getConditionType())
                .thresholdValue(request.getThresholdValue())
                .active(request.getActive() != null ? request.getActive() : true)
                .build();

        return toRuleResponse(alertRuleRepository.save(rule));
    }

    public List<AlertRuleResponse> getAllRules() {
        return alertRuleRepository.findAll()
                .stream()
                .map(this::toRuleResponse)
                .toList();
    }

    @Transactional
    public AlertRuleResponse updateRule(Long id, AlertRuleRequest request) {
        AlertRule rule = findRuleById(id);
        rule.setCityName(request.getCityName().trim());
        rule.setConditionType(request.getConditionType());
        rule.setThresholdValue(request.getThresholdValue());
        rule.setActive(request.getActive());
        return toRuleResponse(alertRuleRepository.save(rule));
    }

    @Transactional
    public void deleteRule(Long id) {
        alertRuleRepository.delete(findRuleById(id));
    }

    public List<AlertLogResponse> getLogs(String cityName) {
        List<AlertLog> logs = (cityName != null && !cityName.isBlank())
                ? alertLogRepository.findAllByCityNameIgnoreCaseOrderByTriggeredAtDesc(cityName)
                : alertLogRepository.findAllByOrderByTriggeredAtDesc();

        return logs.stream().map(this::toLogResponse).toList();
    }

    // ─── Scheduler tərəfindən çağırılır ──────────────────────────────────────

    /**
     * Bütün aktiv qaydaları yoxlayır.
     * Şərt ödənibsə → log saxla + RabbitMQ-ya göndər.
     * Qaytarılan dəyər: neçə qayda tetikləndi.
     */
    @Transactional
    public int evaluateActiveRules() {
        List<AlertRule> activeRules = alertRuleRepository.findAllByActiveTrue();
        int triggeredCount = 0;

        for (AlertRule rule : activeRules) {
            try {
                // 1. Feign Client ilə Weather Service-dən hava məlumatı al
                WeatherResponse weather = weatherServiceClient.getWeather(rule.getCityName());

                // 2. Şərtə uyğun dəyəri çıxar
                Double recorded = extractValue(rule.getConditionType(), weather);
                if (recorded == null) continue;

                // 3. Şərt ödənirsə
                if (isConditionMet(rule.getConditionType(), recorded, rule.getThresholdValue())) {
                    String msg = buildMessage(rule, recorded);
                    LocalDateTime now = LocalDateTime.now();

                    // 4. Alert log yarat
                    AlertLog logEntry = AlertLog.builder()
                            .alertRuleId(rule.getId())
                            .cityName(rule.getCityName())
                            .recordedValue(recorded)
                            .message(msg)
                            .sentToQueue(false)
                            .build();
                    AlertLog savedLog = alertLogRepository.save(logEntry);

                    // 5. RabbitMQ-ya mesaj göndər
                    AlertMessage queueMsg = AlertMessage.builder()
                            .alertLogId(savedLog.getId())
                            .alertRuleId(rule.getId())
                            .cityName(rule.getCityName())
                            .conditionType(rule.getConditionType())
                            .thresholdValue(rule.getThresholdValue())
                            .recordedValue(recorded)
                            .message(msg)
                            .triggeredAt(now)
                            .build();

                    rabbitTemplate.convertAndSend(exchange, routingKey, queueMsg);

                    // 6. Log-u yenilə və qaydanın son tetiklənmə vaxtını saxla
                    savedLog.setSentToQueue(true);
                    alertLogRepository.save(savedLog);

                    rule.setLastTriggeredAt(now);
                    alertRuleRepository.save(rule);

                    log.info("⚠️ Alert tetikləndi: {} - {}", rule.getCityName(), msg);
                    triggeredCount++;
                }

            } catch (Exception ex) {
                log.error("Qayda yoxlanarkən xəta | Rule ID: {} | Şəhər: {} | {}",
                        rule.getId(), rule.getCityName(), ex.getMessage());
            }
        }

        return triggeredCount;
    }

    // ─── Köməkçi metodlar ────────────────────────────────────────────────────

    private Double extractValue(ConditionType type, WeatherResponse weather) {
        return switch (type) {
            case TEMPERATURE_ABOVE, TEMPERATURE_BELOW -> weather.getTemperature();
            case WIND_SPEED_ABOVE -> weather.getWindSpeed();
        };
    }

    private boolean isConditionMet(ConditionType type, Double recorded, Double threshold) {
        return switch (type) {
            case TEMPERATURE_ABOVE -> recorded > threshold;
            case TEMPERATURE_BELOW -> recorded < threshold;
            case WIND_SPEED_ABOVE  -> recorded > threshold;
        };
    }

    private String buildMessage(AlertRule rule, Double recorded) {
        return switch (rule.getConditionType()) {
            case TEMPERATURE_ABOVE -> String.format(
                    "%s şəhərində temperatur %.1f°C-yə çatdı (hədd: > %.1f°C)",
                    rule.getCityName(), recorded, rule.getThresholdValue());
            case TEMPERATURE_BELOW -> String.format(
                    "%s şəhərində temperatur %.1f°C-yə düşdü (hədd: < %.1f°C)",
                    rule.getCityName(), recorded, rule.getThresholdValue());
            case WIND_SPEED_ABOVE -> String.format(
                    "%s şəhərində küləyin sürəti %.1f m/s-ə çatdı (hədd: > %.1f m/s)",
                    rule.getCityName(), recorded, rule.getThresholdValue());
        };
    }

    private AlertRule findRuleById(Long id) {
        return alertRuleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Qayda tapılmadı, ID: " + id));
    }

    private AlertRuleResponse toRuleResponse(AlertRule r) {
        return AlertRuleResponse.builder()
                .id(r.getId())
                .cityName(r.getCityName())
                .conditionType(r.getConditionType())
                .thresholdValue(r.getThresholdValue())
                .active(r.getActive())
                .lastTriggeredAt(r.getLastTriggeredAt())
                .createdAt(r.getCreatedAt())
                .build();
    }

    private AlertLogResponse toLogResponse(AlertLog l) {
        return AlertLogResponse.builder()
                .id(l.getId())
                .alertRuleId(l.getAlertRuleId())
                .cityName(l.getCityName())
                .recordedValue(l.getRecordedValue())
                .message(l.getMessage())
                .sentToQueue(l.getSentToQueue())
                .triggeredAt(l.getTriggeredAt())
                .build();
    }
}
