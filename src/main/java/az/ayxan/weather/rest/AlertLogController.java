package az.ayxan.weather.rest;

import az.ayxan.weather.dto.response.AlertLogResponse;
import az.ayxan.weather.service.AlertRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alerts/logs")
@RequiredArgsConstructor
@Tag(name = "Alert Logs", description = "İşə düşmüş hava xəbərdarlıqlarının tarixçəsi")
public class AlertLogController {

    private final AlertRuleService alertRuleService;

    @GetMapping
    @Operation(summary = "Xəbərdarlıq tarixçəsini gətir (istəyə bağlı şəhər filtrli)")
    public ResponseEntity<List<AlertLogResponse>> getAlertLogs(
            @RequestParam(required = false) String city
    ) {
        return ResponseEntity.ok(alertRuleService.getAlertLogs(city));
    }
}