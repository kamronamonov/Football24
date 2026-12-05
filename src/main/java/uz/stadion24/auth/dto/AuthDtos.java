package uz.stadion24.auth.dto;

import com.stadion24.auth.entity.Role;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank String fullName,
            String username,
            String phoneNumber,
            @NotBlank String password,
            Role role,
            String avatarUrl
    ) {}

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password
    ) {}

    public record GoogleAuthRequest(
            @NotBlank String idToken,
            Role role
    ) {}

    public record UpdateProfileRequest(
            String fullName,
            String avatarUrl,
            String oldPassword,
            String newPassword
    ) {}

    public record CreateOwnerRequest(
            @NotBlank String fullName,
            @NotBlank String username,
            String phoneNumber,
            @NotBlank String password
    ) {}

    public record AuthResponse(
            Long id,
            String token,
            String type,
            String username,
            String phoneNumber,
            String fullName,
            String role,
            String avatarUrl
    ) {}
}