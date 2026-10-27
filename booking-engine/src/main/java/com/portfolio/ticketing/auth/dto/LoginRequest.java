package com.portfolio.ticketing.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "email must be provided") @Email(message = "email must be valid") String email,
        @NotBlank(message = "password cannot be blank")
        @Size(min = 8, max = 64, message = "password must be between 8 and 64 characters")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]+$",
                message = "password must contain at least one letter and one number"
        )
        String password) {
}
