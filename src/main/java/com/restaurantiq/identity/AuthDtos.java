package com.restaurantiq.identity;

import jakarta.validation.constraints.*;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() { }
    public record LoginRequest(@NotNull UUID organizationId, @Email @NotBlank @Size(max=254) String email, @NotBlank String password) { }
    public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds, UUID organizationId, UUID branchId, String role) { }
    public record RegisterRequest(@NotBlank @Size(max=160) String organizationName, @NotBlank @Size(max=120) String branchName, @NotBlank @Size(max=100) String ownerName, @Email @NotBlank @Size(max=254) String email, @NotBlank @Size(min=10,max=100) String password, @Pattern(regexp="[A-Z]{3}") String currency) { }
    public record RegisterResponse(UUID organizationId, UUID branchId, UUID userId, String message) { }
}
