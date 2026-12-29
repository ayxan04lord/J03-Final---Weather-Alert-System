package az.ayxan.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Fallback Controller
 * 
 * Mikroservis əlçatan olmadıqda (down, timeout və s.)
 * istifadəçiyə fallback response qaytarır.
 * 
 * Circuit Breaker pattern-in bir hissəsidir.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    /**
     * User Service fallback
     */
    @GetMapping("/user-service")
    public ResponseEntity<Map<String, Object>> userServiceFallback() {
        return buildFallbackResponse("User Service hal-hazırda əlçatan deyil");
    }

    /**
     * Weather Service fallback
     */
    @GetMapping("/weather-service")
    public ResponseEntity<Map<String, Object>> weatherServiceFallback() {
        return buildFallbackResponse("Weather Service hal-hazırda əlçatan deyil");
    }

    /**
     * Alert Service fallback
     */
    @GetMapping("/alert-service")
    public ResponseEntity<Map<String, Object>> alertServiceFallback() {
        return buildFallbackResponse("Alert Service hal-hazırda əlçatan deyil");
    }

    /**
     * Notification Service fallback
     */
    @GetMapping("/notification-service")
    public ResponseEntity<Map<String, Object>> notificationServiceFallback() {
        return buildFallbackResponse("Notification Service hal-hazırda əlçatan deyil");
    }

    /**
     * Generic fallback response builder
     */
    private ResponseEntity<Map<String, Object>> buildFallbackResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        response.put("error", "Service Unavailable");
        response.put("message", message);
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }
}
