package com.portfolio.ticketing.user_management.internal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRegisterRequest(

        @NotBlank(message = "firstName cannot be blank")
        @Size(min = 2, max = 50, message = "firstName must be between 2 and 50 characters")
        String firstName,

        @NotBlank(message = "lastName cannot be blank")
        @Size(min = 2, max = 50, message = "lastName must be between 2 and 50 characters")
        String lastName,

        @NotBlank(message = "email cannot be blank")
        @Email(message = "email must be valid")
        @Size(max = 100, message = "email is too long")
        String email,

        @NotBlank(message = "password cannot be blank")
        @Size(min = 8, max = 64, message = "password must be between 8 and 64 characters")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]+$",
                message = "password must contain at least one letter and one number"
        )
        String password
) {
    @Override
    public String toString() {
        return "RegisterUserRequest{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", password='[PROTECTED]'" +
                '}';
    }
}