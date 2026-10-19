package com.portfolio.ticketing.user_management.controller;

import com.portfolio.ticketing.user_management.dto.UserRegisterRequest;
import com.portfolio.ticketing.user_management.dto.UserResponse;
import com.portfolio.ticketing.user_management.service.UserRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UserRegistrationService registrationService;

    public AuthController(UserRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody @Valid UserRegisterRequest request) {
        return registrationService.register(request);
    }
}
