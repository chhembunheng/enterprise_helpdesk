package com.stk.auth_service.dto;

<<<<<<< Updated upstream
import jakarta.validation.constraints.*;

public record LoginRequest(
    @NotBlank @Size(max = 50) String username,
    @NotBlank @Size(max = 64) String password
) {}
=======
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) { }
>>>>>>> Stashed changes
