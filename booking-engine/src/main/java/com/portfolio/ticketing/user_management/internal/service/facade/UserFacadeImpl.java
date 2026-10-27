package com.portfolio.ticketing.user_management.internal.service.facade;


import com.portfolio.ticketing.user_management.api.dto.UserCredentialsResponse;
import com.portfolio.ticketing.user_management.api.port.UserFacade;
import com.portfolio.ticketing.user_management.internal.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserFacadeImpl implements UserFacade {
    private final UserRepository repository;

    public UserFacadeImpl(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<UserCredentialsResponse> findCredentialsByEmail(String email) {
        return repository.findByEmail(email)
                .map(user -> new UserCredentialsResponse(
                        user.getId(),
                        user.getEmail(),
                        user.getHash(),
                        user.getRole(),
                        user.isActive()
                ));
    }

    @Override
    public Optional<UserCredentialsResponse> findCredentialsById(UUID userId) {
        return repository.findById(userId)
                .map(user -> new UserCredentialsResponse(
                        user.getId(),
                        user.getEmail(),
                        user.getHash(),
                        user.getRole(),
                        user.isActive()
                ));
    }
}
