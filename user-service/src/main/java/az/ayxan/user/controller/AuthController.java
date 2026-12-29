package az.ayxan.user.controller;

import az.ayxan.user.dto.AuthResponse;
import az.ayxan.user.dto.LoginRequest;
import az.ayxan.user.dto.RegisterRequest;
import az.ayxan.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Qeydiyyat və giriş endpoint-ləri")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Yeni istifadəçi qeydiyyatı",
               description = "İstifadəçi qeydiyyatdan keçir və JWT token alır")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Uğurlu qeydiyyat",
                content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validasiya xətası"),
        @ApiResponse(responseCode = "409", description = "Username/email artıq mövcuddur")
    })
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Qeydiyyat sorğusu: {}", request.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "İstifadəçi girişi",
               description = "Login edib JWT token alın")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Uğurlu giriş",
                content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "400", description = "Yanlış username/password")
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login sorğusu: {}", request.getUsername());
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/validate")
    @Operation(summary = "JWT token yoxlama",
               description = "Token-in etibarlı olub-olmadığını yoxlayır")
    public ResponseEntity<Boolean> validateToken(
            @RequestParam String token,
            @RequestParam String username) {
        return ResponseEntity.ok(authService.validateToken(token, username));
    }
}
