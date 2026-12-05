package uz.stadion24.auth.controller;

import com.stadion24.auth.dto.AuthDtos.*;
import com.stadion24.auth.service.AuthService;
import com.stadion24.auth.util.TelegramAuthValidator;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final TelegramAuthValidator telegramAuthValidator;

    public AuthController(AuthService authService, TelegramAuthValidator telegramAuthValidator) {
        this.authService = authService;
        this.telegramAuthValidator = telegramAuthValidator;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleAuth(@Valid @RequestBody GoogleAuthRequest request) {
        return ResponseEntity.ok(authService.authenticateGoogle(request));
    }

    @PostMapping("/telegram")
    public ResponseEntity<AuthResponse> loginWithTelegram(@RequestBody Map<String, String> payload) {
        String initData = payload.get("initData");
        if (initData == null || !telegramAuthValidator.validate(initData)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(authService.loginWithTelegram(initData));
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<AuthResponse> getProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(authService.getProfile(userId));
    }

    @PutMapping("/profile/{userId}")
    public ResponseEntity<AuthResponse> updateProfile(
            @PathVariable Long userId,
            @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(authService.updateProfile(userId, request));
    }
}