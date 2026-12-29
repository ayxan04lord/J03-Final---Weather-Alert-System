package az.ayxan.user.service;

import az.ayxan.user.dto.AuthResponse;
import az.ayxan.user.dto.LoginRequest;
import az.ayxan.user.dto.RegisterRequest;
import az.ayxan.user.entity.Role;
import az.ayxan.user.entity.User;
import az.ayxan.user.repository.UserRepository;
import az.ayxan.user.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication Service
 * 
 * Qeydiyyat və login funksionallığı.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * İstifadəçi qeydiyyatı
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Username və email mövcudluğunu yoxla
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username artıq mövcuddur: " + request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email artıq mövcuddur: " + request.getEmail());
        }

        // User yarat
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .role(Role.USER)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("Yeni istifadəçi qeydiyyatdan keçdi: {}", savedUser.getUsername());

        // JWT token yarat
        String token = jwtUtil.generateToken(savedUser.getUsername(), savedUser.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .role(savedUser.getRole().name())
                .build();
    }

    /**
     * İstifadəçi girişi
     */
    public AuthResponse login(LoginRequest request) {
        // İstifadəçini tap
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("İstifadəçi tapılmadı"));

        // Password yoxla
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Yanlış password");
        }

        // Active olub-olmadığını yoxla
        if (!user.getActive()) {
            throw new IllegalArgumentException("İstifadəçi hesabı deaktiv edilib");
        }

        log.info("İstifadəçi daxil oldu: {}", user.getUsername());

        // JWT token yarat
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    /**
     * Token validate et
     */
    public boolean validateToken(String token, String username) {
        try {
            return jwtUtil.validateToken(token, username);
        } catch (Exception e) {
            log.error("Token validation xətası: {}", e.getMessage());
            return false;
        }
    }
}
