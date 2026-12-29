package az.ayxan.weather.rest;

import az.ayxan.weather.dto.request.AlertRuleRequest;
import az.ayxan.weather.dto.request.AlertRuleUpdateRequest;
import az.ayxan.weather.dto.response.AlertRuleResponse;
import az.ayxan.weather.service.AlertRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/alerts/rules")
@RequiredArgsConstructor
@Tag(name = "Alert Rules", description = "Hava xəbərdarlıq qaydalarının idarə edilməsi")
public class AlertRuleController {

    private final AlertRuleService alertRuleService;

    @PostMapping
    @Operation(summary = "Yeni xəbərdarlıq qaydası yarat")
    public ResponseEntity<AlertRuleResponse> createRule(@Valid @RequestBody AlertRuleRequest request) {
        AlertRuleResponse response = alertRuleService.createRule(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Bütün xəbərdarlıq qaydalarını gətir")
    public ResponseEntity<List<AlertRuleResponse>> getAllRules() {
        return ResponseEntity.ok(alertRuleService.getAllRules());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mövcud xəbərdarlıq qaydasını yenilə")
    public ResponseEntity<AlertRuleResponse> updateRule(
            @PathVariable Long id,
            @Valid @RequestBody AlertRuleUpdateRequest request
    ) {
        return ResponseEntity.ok(alertRuleService.updateRule(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xəbərdarlıq qaydasını sil")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        alertRuleService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/evaluate")
    @Operation(summary = "Aktiv qaydaları dərhal əl ilə yoxla (Scheduler-i gözləmədən)")
    public ResponseEntity<Map<String, Object>> evaluateNow() {
        int triggeredCount = alertRuleService.evaluateActiveRules();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Aktiv qaydalar yoxlanıldı");
        body.put("triggeredAlertsCount", triggeredCount);
        return ResponseEntity.ok(body);
    }
}