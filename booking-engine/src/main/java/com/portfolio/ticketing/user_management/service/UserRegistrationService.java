package com.portfolio.ticketing.user_management.service;

import com.portfolio.ticketing.user_management.dto.UserRegisterRequest;
import com.portfolio.ticketing.user_management.dto.UserResponse;
import com.portfolio.ticketing.user_management.entity.User;
import com.portfolio.ticketing.user_management.entity.UserRole;
import com.portfolio.ticketing.user_management.exception.EmailAlreadyTakenException;
import com.portfolio.ticketing.user_management.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class UserRegistrationService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(rollbackFor = Exception.class)
    public UserResponse register(UserRegisterRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new EmailAlreadyTakenException(request.email());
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
}
