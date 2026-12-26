package com.olugbayike.taskManager.user.auth;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class AuthResponseDto {
    private String accessToken;
    private String refreshToken;
    private long expiresIn;
}
