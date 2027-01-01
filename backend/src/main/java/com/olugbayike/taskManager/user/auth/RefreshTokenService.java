package com.olugbayike.taskManager.user.auth;

import com.google.common.hash.Hashing;
import com.olugbayike.taskManager.exceptions.RefreshTokenException;
import com.olugbayike.taskManager.user.CustomUserDetails;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Base64.Encoder base64Encoder = Base64.getUrlEncoder().withoutPadding();

    private Long refreshTokenExpiry;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${security.jwt.refresh-token.expiration-time}") Long refreshTokenExpiry
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenExpiry = refreshTokenExpiry;
    }

    public String generateRefreshToken() {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        return base64Encoder.encodeToString(randomBytes);
    }

    public String hashToken(String token) {
        return Hashing.sha256().hashString(token, StandardCharsets.UTF_8)
                .toString();
    }

    @Transactional
    public String createAndStoreRefreshToken(CustomUserDetails userDetails) {
        String token = generateRefreshToken();
        String hashedToken = hashToken(token);
        RefreshToken refreshToken = new RefreshToken(
                hashedToken,
                userDetails.user(),
                false,
                Instant.now().plusMillis(refreshTokenExpiry)
        );

        refreshTokenRepository.save(refreshToken);

        return token;
    }

    public RefreshToken validateRefreshToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()){
            throw new RefreshTokenException("Invalid or expired refresh token.");
        }

        String hashedToken = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(hashedToken)
                .orElseThrow(() -> new RefreshTokenException("Invalid or expired refresh token."));

        if (refreshToken.isRevoked()) {
            throw new RefreshTokenException("Invalid or expired refresh token.");
        } else if (!refreshToken.getExpiryDate().isAfter(Instant.now())) {
            throw new RefreshTokenException("Invalid or expired refresh token.");
        }

        return refreshToken;
    }

    @Transactional
    public RefreshTokenRotationResult rotateRefreshToken(String rawToken) {
        RefreshToken refreshToken = validateRefreshToken(rawToken);
        refreshToken.setRevoked(true);
        String newRawToken = generateRefreshToken();
        String hashedNewRawToken = hashToken(newRawToken);

//        var auth = SecurityContextHolder.getContext().getAuthentication();
//        assert auth != null;
//        CustomUserDetails cu = (CustomUserDetails)auth.getPrincipal();

        RefreshToken savedToken = refreshTokenRepository.save(
                new RefreshToken(
                        hashedNewRawToken,
                        refreshToken.getUser(),
                        false,
                        Instant.now().plusMillis(refreshTokenExpiry)
                )
        );

        return new RefreshTokenRotationResult(
                newRawToken,
                savedToken
        );
    }

    @Transactional
    public void revokeRefreshToken(String rawToken) {
        RefreshToken oldToken = validateRefreshToken(rawToken);
        oldToken.setRevoked(true);
    }
}
