package com.portfolio.ticketing.auth.repository;

import com.portfolio.ticketing.auth.entity.RefreshToken;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends CrudRepository<RefreshToken, String> {
    void deleteByUserId(String userId);
}
