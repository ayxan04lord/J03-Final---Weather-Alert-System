package az.ayxan.alert.controller;

import az.ayxan.alert.dto.AlertLogResponse;
import az.ayxan.alert.service.AlertRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alert-logs")
@RequiredArgsConstructor
@Tag(name = "Alert Logs", description = "Tetiklənmiş xəbərdarlıqların tarixi")
public class AlertLogController {

    private final AlertRuleService alertRuleService;

    @GetMapping
    @Operation(summary = "Alert log-larını göstər (city parametri opsionaldır)")
    public ResponseEntity<List<AlertLogResponse>> getLogs(
            @RequestParam(required = false) String city) {
        return ResponseEntity.ok(alertRuleService.getLogs(city));
    }
}
