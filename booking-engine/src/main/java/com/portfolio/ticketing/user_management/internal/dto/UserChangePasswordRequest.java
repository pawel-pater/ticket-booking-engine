package com.portfolio.ticketing.user_management.internal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserChangePasswordRequest(
        @NotBlank(message = "oldPassword cannot be blank")
        @Size(min = 8, max = 64, message = "oldPassword must be between 8 and 64 characters")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]+$",
                message = "oldPassword must contain at least one letter and one number"
        )
        String oldPassword,
        @NotBlank(message = "newPassword cannot be blank")
        @Size(min = 8, max = 64, message = "newPassword must be between 8 and 64 characters")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]+$",
                message = "newPassword must contain at least one letter and one number"
        )
        String newPassword,
        @NotBlank(message = "repeatPassword cannot be blank")
        @Size(min = 8, max = 64, message = "repeatPassword must be between 8 and 64 characters")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]+$",
                message = "repeatPassword must contain at least one letter and one number"
        )
        String repeatPassword
) {
}
