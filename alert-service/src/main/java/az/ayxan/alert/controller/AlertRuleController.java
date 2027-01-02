package az.ayxan.alert.controller;

import az.ayxan.alert.dto.AlertRuleRequest;
import az.ayxan.alert.dto.AlertRuleResponse;
import az.ayxan.alert.service.AlertRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alert-rules")
@RequiredArgsConstructor
@Tag(name = "Alert Rules", description = "Hava xəbərdarlığı qaydaları")
public class AlertRuleController {

    private final AlertRuleService alertRuleService;

    @PostMapping
    @Operation(summary = "Yeni xəbərdarlıq qaydası yarat")
    public ResponseEntity<AlertRuleResponse> create(@Valid @RequestBody AlertRuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alertRuleService.createRule(request));
    }

    @GetMapping
    @Operation(summary = "Bütün qaydaları göstər")
    public ResponseEntity<List<AlertRuleResponse>> getAll() {
        return ResponseEntity.ok(alertRuleService.getAllRules());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Qaydanı yenilə")
    public ResponseEntity<AlertRuleResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AlertRuleRequest request) {
        return ResponseEntity.ok(alertRuleService.updateRule(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Qaydanı sil")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        alertRuleService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }
}
