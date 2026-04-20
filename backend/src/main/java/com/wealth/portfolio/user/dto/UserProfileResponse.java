package com.wealth.portfolio.user.dto;

import com.wealth.portfolio.user.model.AppUser;
import com.wealth.portfolio.user.model.UserRole;
import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(
    UUID id,
    String firstName,
    String lastName,
    String email,
    UserRole role,
    Instant createdAt,
    Instant updatedAt
) {
    public static UserProfileResponse from(AppUser user) {
        return new UserProfileResponse(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            user.getRole(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
}
