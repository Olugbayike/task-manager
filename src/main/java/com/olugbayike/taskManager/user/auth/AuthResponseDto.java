package com.olugbayike.taskManager.user.auth;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AuthResponseDto {
    private String accessToken;
    private String refreshToken;
    private long expiresIn;
}
