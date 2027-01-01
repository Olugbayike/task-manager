package com.olugbayike.taskManager.user.auth;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequestDto (
        @NotBlank String refreshToken
){
}
