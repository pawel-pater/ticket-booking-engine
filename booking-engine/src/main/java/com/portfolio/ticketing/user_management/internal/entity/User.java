package com.portfolio.ticketing.user_management.internal.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String firstName;
    private String lastName;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @Column(unique = true)
    private String email;

    private String hash;

    @Column(nullable = false)
    private boolean isActive = true;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    public static User register(String firstName, String lastName, String email, String passwordHash) {
        User user = new User();
        user.firstName = firstName;
        user.lastName = lastName;
        user.email = email.toLowerCase().trim();
        user.hash = passwordHash;
        user.isActive = true;
        user.role = UserRole.CUSTOMER;
        return user;
    }

    public static User create(String firstName, String lastName, String email, String passwordHash, UserRole role) {
        User user = new User();
        user.firstName = firstName;
        user.lastName = lastName;
        user.email = email.toLowerCase().trim();
        user.hash = passwordHash;
        user.isActive = true;
        user.role = role;
        return user;
    }

    public void updateProfile(String firstName, String lastName, String email) {
        if (firstName != null) this.firstName = firstName;
        if (lastName != null) this.lastName = lastName;
        if (email != null) this.email = email;
    }

    public void changePassword(String newHash) {
        this.hash = newHash;
    }

}
