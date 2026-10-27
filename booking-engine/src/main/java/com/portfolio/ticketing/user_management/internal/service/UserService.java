package com.portfolio.ticketing.user_management.internal.service;

import com.portfolio.ticketing.core.common.exception.ForbiddenException;
import com.portfolio.ticketing.core.common.exception.UserNotFoundException;
import com.portfolio.ticketing.core.security.SecurityUserContext;
import com.portfolio.ticketing.user_management.internal.dto.UserChangePasswordRequest;
import com.portfolio.ticketing.user_management.internal.dto.UserRegisterRequest;
import com.portfolio.ticketing.user_management.internal.dto.UserResponse;
import com.portfolio.ticketing.user_management.internal.dto.UserUpdateRequest;
import com.portfolio.ticketing.user_management.internal.entity.User;
import com.portfolio.ticketing.user_management.internal.entity.UserRole;
import com.portfolio.ticketing.user_management.internal.exception.EmailAlreadyTakenException;
import com.portfolio.ticketing.user_management.internal.exception.OldPasswordIsIncorrectException;
import com.portfolio.ticketing.user_management.internal.exception.PasswordsAreNotEqualsException;
import com.portfolio.ticketing.user_management.internal.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(rollbackFor = Exception.class)
    public UserResponse register(UserRegisterRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new EmailAlreadyTakenException("email is already taken");
        }

        User createdUser = new User();

        createdUser.setFirstName(request.firstName());
        createdUser.setLastName(request.lastName());
        createdUser.setEmail(request.email());
        createdUser.setRole(UserRole.CUSTOMER);
        createdUser.setActive(true);

        String hashed = passwordEncoder.encode(request.password());
        createdUser.setHash(hashed);

        try {
            repository.saveAndFlush(createdUser);
        } catch (DataIntegrityViolationException ex) {
            throw new EmailAlreadyTakenException(request.email());
        }

        return UserResponse.fromEntity(createdUser);
    }

    @Transactional(readOnly = true)
    public UserResponse getSelf(UUID userId) {
        User user = repository.findById(userId).orElseThrow(() -> new UserNotFoundException("user with id: " + userId + " not found"));

        return UserResponse.fromEntity(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public void changePassword(UUID userId, UserChangePasswordRequest request) {
        User user = repository.findById(userId).orElseThrow(() -> new UserNotFoundException("user with id: " + userId + " not found"));

        if (!request.newPassword().equals(request.repeatPassword())) {
            throw new PasswordsAreNotEqualsException("newPassword and repeatPassword are not the same");
        }

        if (!passwordEncoder.matches(request.oldPassword(), user.getHash())) {
            throw new OldPasswordIsIncorrectException("given oldPassword is incorrect");
        }

        String newPasswordHash = passwordEncoder.encode(request.newPassword());
        user.setHash(newPasswordHash);

        repository.save(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public UserResponse update(SecurityUserContext ctx, UUID userId, UserUpdateRequest request) {
        User foundUser = repository.findById(userId).orElseThrow(() -> new UserNotFoundException("user with id: " + userId + " not found"));

        if (!ctx.role().equals(UserRole.ADMIN.toString()) && !ctx.id().equals(userId)) {
            throw new ForbiddenException("action is forbidden");
        }

        if (request.email() != null) {
            if (!foundUser.getEmail().equals(request.email()) && repository.existsByEmailNotInId(request.email(), userId)) {
                throw new EmailAlreadyTakenException("email is already taken");
            }
            foundUser.setEmail(request.email());
        }

        if (request.firstName() != null) {
            foundUser.setFirstName(request.firstName());
        }

        if (request.lastName() != null) {
            foundUser.setLastName(request.lastName());
        }

        try {
            repository.saveAndFlush(foundUser);
        } catch (DataIntegrityViolationException ex) {
            throw new EmailAlreadyTakenException(request.email());
        }

        return UserResponse.fromEntity(foundUser);
    }
}
