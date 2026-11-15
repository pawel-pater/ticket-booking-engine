package com.portfolio.ticketing.user_management.internal.service;

import com.portfolio.ticketing.user_management.internal.dto.UserChangePasswordRequest;
import com.portfolio.ticketing.user_management.internal.dto.UserRegisterRequest;
import com.portfolio.ticketing.user_management.internal.dto.UserResponse;
import com.portfolio.ticketing.user_management.internal.dto.UserUpdateRequest;
import com.portfolio.ticketing.user_management.internal.entity.User;
import com.portfolio.ticketing.user_management.internal.exception.EmailAlreadyTakenException;
import com.portfolio.ticketing.user_management.internal.exception.OldPasswordIsIncorrectException;
import com.portfolio.ticketing.user_management.internal.exception.PasswordsDoNotMatchException;
import com.portfolio.ticketing.user_management.internal.exception.UserNotFoundException;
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

    @Transactional
    public UserResponse register(UserRegisterRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new EmailAlreadyTakenException(request.email());
        }

        String hashed = passwordEncoder.encode(request.password());
        User createdUser = User.register(request.firstName(), request.lastName(), request.email(), hashed);

        try {
            repository.saveAndFlush(createdUser);
        } catch (DataIntegrityViolationException ex) {
            String errorMessage = ex.getMostSpecificCause() != null ?
                    ex.getMostSpecificCause().getMessage() : "";
            if (errorMessage.toLowerCase().contains("email")) {

                throw new EmailAlreadyTakenException(request.email());
            }
            throw ex;
        }

        return UserResponse.fromEntity(createdUser);
    }

    @Transactional(readOnly = true)
    public UserResponse getSelf(UUID userId) {
        User user = repository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

        return UserResponse.fromEntity(user);
    }

    @Transactional
    public void changePassword(UUID userId, UserChangePasswordRequest request) {
        User user = repository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

        if (!request.newPassword().equals(request.repeatPassword())) {
            throw new PasswordsDoNotMatchException();
        }

        if (!passwordEncoder.matches(request.oldPassword(), user.getHash())) {
            throw new OldPasswordIsIncorrectException();
        }

        String newPasswordHash = passwordEncoder.encode(request.newPassword());
        user.changePassword(newPasswordHash);

        repository.save(user);
    }

    @Transactional
    public UserResponse update(UUID userId, UserUpdateRequest request) {
        User foundUser = repository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

        if (request.email() != null) {
            if (!foundUser.getEmail().equals(request.email()) && repository.existsByEmailNotInId(request.email(), userId)) {
                throw new EmailAlreadyTakenException(request.email());
            }
        }

        foundUser.updateProfile(request.firstName(), request.lastName(), request.email());

        try {
            repository.saveAndFlush(foundUser);
        } catch (DataIntegrityViolationException ex) {
            String errorMessage = ex.getMostSpecificCause() != null ?
                    ex.getMostSpecificCause().getMessage() : "";
            if (errorMessage.toLowerCase().contains("email")) {

                throw new EmailAlreadyTakenException(request.email());
            }
            throw ex;
        }

        return UserResponse.fromEntity(foundUser);
    }
}
