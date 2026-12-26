package com.olugbayike.taskManager.user.auth;


public record RefreshTokenRotationResult(
        String newRawToken,
        RefreshToken savedToken
) {
}
