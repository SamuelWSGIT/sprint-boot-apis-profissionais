package br.com.hermex.auth;

import java.time.Instant;
import java.util.UUID;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Contratos públicos de autenticação, separados das entidades do banco. */
public final class AuthDtos {
    private AuthDtos() { }
    public record RegisterRequest(@NotBlank @Size(min=2,max=120) String name,
            @NotBlank @Email @Size(max=254) String email,
            @NotBlank @Size(min=8,max=72) String password) { }
    public record LoginRequest(@NotBlank @Email String email,@NotBlank String password) { }
    public record UpdateProfileRequest(@NotBlank @Size(min=2,max=120) String name,
            @NotBlank @Email @Size(max=254) String email) { }
    public record ChangePasswordRequest(@NotBlank String currentPassword,@NotBlank @Size(min=8,max=72) String newPassword) { }
    public record UserResponse(UUID id,String name,String email,Instant createdAt) { }
    public record TokenResponse(String accessToken,String tokenType,Instant expiresAt,UserResponse user) { }
}
