package com.portfolio.ticketing.user_management.internal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserChangePasswordRequest(
                @NotBlank(message = "oldPassword cannot be blank") String oldPassword,

                @NotBlank(message = "newPassword cannot be blank") @Size(min = 8, max = 64, message = "newPassword must be between 8 and 64 characters") @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]+$", message = "newPassword must contain at least one letter and one number") String newPassword) {
}
