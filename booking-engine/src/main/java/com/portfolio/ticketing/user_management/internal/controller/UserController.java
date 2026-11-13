package com.portfolio.ticketing.user_management.internal.controller;

import com.portfolio.ticketing.core.security.SecurityUserContext;
import com.portfolio.ticketing.user_management.internal.dto.UserChangePasswordRequest;
import com.portfolio.ticketing.user_management.internal.dto.UserRegisterRequest;
import com.portfolio.ticketing.user_management.internal.dto.UserResponse;
import com.portfolio.ticketing.user_management.internal.dto.UserUpdateRequest;
import com.portfolio.ticketing.user_management.internal.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public UserResponse getSelf(@AuthenticationPrincipal SecurityUserContext ctx) {
        return service.getSelf(ctx.id());
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody @Valid UserRegisterRequest request) {
        return service.register(request);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.OK)
    public void changePassword(@AuthenticationPrincipal SecurityUserContext userContext, @RequestBody @Valid UserChangePasswordRequest request) {
        service.changePassword(userContext.id(), request);
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.id")
    public UserResponse update(@PathVariable("id") UUID userId, @RequestBody @Valid UserUpdateRequest request) {
        return service.update(userId, request);
    }
}
