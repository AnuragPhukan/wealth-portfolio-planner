package com.wealth.portfolio.auth.dto;

import com.wealth.portfolio.user.dto.UserProfileResponse;

public record AuthResponse(
    String accessToken,
    String tokenType,
    long expiresInSeconds,
    UserProfileResponse user
) {
}
