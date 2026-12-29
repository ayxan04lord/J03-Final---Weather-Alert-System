package az.ayxan.user.controller;

import az.ayxan.user.dto.AuthResponse;
import az.ayxan.user.dto.LoginRequest;
import az.ayxan.user.dto.RegisterRequest;
import az.ayxan.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller
 * 
 * Qeydiyyat və login endpoint-ləri
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    /**
     * İstifadəçi qeydiyyatı
     * 
     * POST /api/v1/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Qeydiyyat sorğusu: {}", request.getUsername());
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * İstifadəçi girişi
     * 
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login sorğusu: {}", request.getUsername());
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Token validation (Gateway və ya digər servislər üçün)
     * 
     * GET /api/v1/auth/validate?token=...&username=...
     */
    @GetMapping("/validate")
    public ResponseEntity<Boolean> validateToken(
            @RequestParam String token,
            @RequestParam String username
    ) {
        boolean isValid = authService.validateToken(token, username);
        return ResponseEntity.ok(isValid);
    }
}
