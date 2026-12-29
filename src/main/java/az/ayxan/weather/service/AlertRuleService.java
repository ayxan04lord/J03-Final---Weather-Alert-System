package az.ayxan.weather.service;

import az.ayxan.weather.dao.entity.AlertLog;
import az.ayxan.weather.dao.entity.AlertRule;
import az.ayxan.weather.dao.entity.ConditionType;
import az.ayxan.weather.dao.entity.SavedCity;
import az.ayxan.weather.dao.repository.AlertLogRepository;
import az.ayxan.weather.dao.repository.AlertRuleRepository;
import az.ayxan.weather.dto.request.AlertRuleRequest;
import az.ayxan.weather.dto.request.AlertRuleUpdateRequest;
import az.ayxan.weather.dto.response.AlertLogResponse;
import az.ayxan.weather.dto.response.AlertRuleResponse;
import az.ayxan.weather.dto.response.WeatherResponse;
import az.ayxan.weather.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    private final SavedCityService savedCityService;
    private final WeatherService weatherService;
    private final AlertNotificationProducer alertNotificationProducer;

    @Transactional
    public AlertRuleResponse createRule(AlertRuleRequest request) {
        SavedCity city = savedCityService.getCityEntityById(request.getSavedCityId());

        AlertRule rule = AlertRule.builder()
                .savedCity(city)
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
    public AlertRuleResponse updateRule(Long ruleId, AlertRuleUpdateRequest request) {
        AlertRule rule = alertRuleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Xəbərdarlıq qaydası tapılmadı, ID: " + ruleId));

        rule.setConditionType(request.getConditionType());
        rule.setThresholdValue(request.getThresholdValue());
        rule.setActive(request.getActive());

        return toRuleResponse(alertRuleRepository.save(rule));
    }

    @Transactional
    public void deleteRule(Long ruleId) {
        AlertRule rule = alertRuleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Xəbərdarlıq qaydası tapılmadı, ID: " + ruleId));
        alertRuleRepository.delete(rule);
    }

    public List<AlertLogResponse> getAlertLogs(String cityName) {
        List<AlertLog> logs = (cityName != null && !cityName.isBlank())
                ? alertLogRepository.findAllByCityNameIgnoreCaseOrderByTriggeredAtDesc(cityName.trim())
                : alertLogRepository.findAllByOrderByTriggeredAtDesc();

        return logs.stream()
                .map(this::toLogResponse)
                .toList();
    }

    @Transactional
    public int evaluateActiveRules() {
        List<AlertRule> activeRules = alertRuleRepository.findAllByActiveTrue();
        int triggeredCount = 0;

        for (AlertRule rule : activeRules) {
            String cityName = rule.getSavedCity().getCityName();
            try {
                WeatherResponse weather = weatherService.getCurrentWeather(cityName);
                Double recordedValue = extractRecordedValue(rule.getConditionType(), weather);

                if (recordedValue != null && isConditionMet(rule.getConditionType(), recordedValue, rule.getThresholdValue())) {
                    String alertText = buildAlertMessage(cityName, rule.getConditionType(), recordedValue, rule.getThresholdValue());
                    LocalDateTime now = LocalDateTime.now();

                    AlertLog logEntry = AlertLog.builder()
                            .alertRule(rule)
                            .cityName(cityName)
                            .recordedValue(recordedValue)
                            .message(alertText)
                            .sentToQueue(false)
                            .build();

                    AlertLog savedLog = alertLogRepository.save(logEntry);

                    WeatherAlertMessage queueMessage = WeatherAlertMessage.builder()
                            .alertLogId(savedLog.getId())
                            .alertRuleId(rule.getId())
                            .cityName(cityName)
                            .conditionType(rule.getConditionType())
                            .thresholdValue(rule.getThresholdValue())
                            .recordedValue(recordedValue)
                            .message(alertText)
                            .triggeredAt(now)
                            .build();

                    boolean sent = alertNotificationProducer.sendAlertNotification(queueMessage);
                    savedLog.setSentToQueue(sent);
                    alertLogRepository.save(savedLog);

                    rule.setLastTriggeredAt(now);
                    alertRuleRepository.save(rule);

                    triggeredCount++;
                }
            } catch (Exception ex) {
                log.error("Qayda yoxlanarkən xəta baş verdi | Rule ID: {} | Şəhər: {} | Səbəb: {}",
                        rule.getId(), cityName, ex.getMessage());
            }
        }

        return triggeredCount;
    }

    private Double extractRecordedValue(ConditionType type, WeatherResponse weather) {
        return switch (type) {
            case TEMPERATURE_BELOW, TEMPERATURE_ABOVE -> weather.getTemperature();
            case WIND_SPEED_ABOVE -> weather.getWindSpeed();
        };
    }

    private boolean isConditionMet(ConditionType type, Double recordedValue, Double thresholdValue) {
        return switch (type) {
            case TEMPERATURE_BELOW -> recordedValue < thresholdValue;
            case TEMPERATURE_ABOVE -> recordedValue > thresholdValue;
            case WIND_SPEED_ABOVE -> recordedValue > thresholdValue;
        };
    }

    private String buildAlertMessage(String cityName, ConditionType type, Double recorded, Double threshold) {
        return switch (type) {
            case TEMPERATURE_BELOW -> String.format(
                    "%s şəhərində temperatur %.1f°C-yə düşüb (hədd: < %.1f°C)", cityName, recorded, threshold
            );
            case TEMPERATURE_ABOVE -> String.format(
                    "%s şəhərində temperatur %.1f°C-yə qalxıb (hədd: > %.1f°C)", cityName, recorded, threshold
            );
            case WIND_SPEED_ABOVE -> String.format(
                    "%s şəhərində küləyin sürəti %.1f m/s-ə çatıb (hədd: > %.1f m/s)", cityName, recorded, threshold
            );
        };
    }

    private AlertRuleResponse toRuleResponse(AlertRule rule) {
        return AlertRuleResponse.builder()
                .id(rule.getId())
                .savedCityId(rule.getSavedCity().getId())
                .cityName(rule.getSavedCity().getCityName())
                .conditionType(rule.getConditionType())
                .thresholdValue(rule.getThresholdValue())
                .active(rule.getActive())
                .lastTriggeredAt(rule.getLastTriggeredAt())
                .createdAt(rule.getCreatedAt())
                .build();
    }

    private AlertLogResponse toLogResponse(AlertLog logEntity) {
        return AlertLogResponse.builder()
                .id(logEntity.getId())
                .alertRuleId(logEntity.getAlertRule().getId())
                .cityName(logEntity.getCityName())
                .recordedValue(logEntity.getRecordedValue())
                .message(logEntity.getMessage())
                .sentToQueue(logEntity.getSentToQueue())
                .triggeredAt(logEntity.getTriggeredAt())
                .build();
    }
}