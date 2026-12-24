package com.olugbayike.taskManager.user.auth;

import com.olugbayike.taskManager.exceptions.RefreshTokenException;
import com.olugbayike.taskManager.user.CustomUserDetails;
import com.olugbayike.taskManager.user.Role;
import com.olugbayike.taskManager.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenServiceTest {
    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private RefreshTokenService refreshTokenService;
    private CustomUserDetails cu;
    private User user;

    private RefreshToken validToken;
    @Captor
    ArgumentCaptor<RefreshToken> refreshTokenCaptor;

    @BeforeEach
    void init() {
        user = new User(
                1L,
                "john",
                "password",
                "john@email.com",
                Role.USER,
                LocalDateTime.now()
        );
        cu = new CustomUserDetails(
                new User(
                        1L,
                        "john",
                        "password",
                        "john@email.com",
                        Role.USER,
                        LocalDateTime.now()
                )
        );
        refreshTokenService = new RefreshTokenService(refreshTokenRepository, 604800000L);
    }

    @Test
    void createAndStoreRefreshToken_WhenCalled_SavesHashedTokenAndReturnsRawToken() {
//        when(refreshToken)
        String rawToken = refreshTokenService.createAndStoreRefreshToken(
                cu
        );

        assertNotNull(rawToken);
        verify(refreshTokenRepository).save(refreshTokenCaptor.capture());
        RefreshToken refreshToken = refreshTokenCaptor.getValue();

        assertEquals(refreshTokenService.hashToken(rawToken), refreshToken.getTokenHash());
        assertEquals(cu.getUserID(), refreshToken.getUser().getId());
        assertFalse(refreshToken.isRevoked());
        assertTrue(refreshToken.getExpiryDate().toEpochMilli() <= (Instant.now().plusMillis(604800000).toEpochMilli()));

    }

    @Test
    void validateRefreshToken_ValidToken_ReturnsRefreshTokenEntity() {
        String rawToken = refreshTokenService.createAndStoreRefreshToken(cu);
        String expectedHash = refreshTokenService.hashToken(rawToken);

        RefreshToken validToken = new RefreshToken(
                1L,
                expectedHash,
                user,
                Instant.now().plusMillis(604_800_000L),
                false,
                Instant.now()
        );

        when(refreshTokenRepository.findByTokenHash(expectedHash))
                .thenReturn(Optional.of(validToken));

        RefreshToken token = refreshTokenService.validateRefreshToken(rawToken);

        assertEquals(expectedHash, token.getTokenHash());
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void validateRefreshToken_UnknownToken_ThrowsRefreshTokenException() {
        String rawToken = refreshTokenService.createAndStoreRefreshToken(cu);
        String expectedHash = refreshTokenService.hashToken(rawToken);

        RefreshToken validToken = new RefreshToken(
                1L,
                expectedHash,
                user,
                Instant.now().plusMillis(604_800_000L),
                false,
                Instant.now()
        );

        when(refreshTokenRepository.findByTokenHash(expectedHash))
                .thenReturn(Optional.empty());

//        RefreshToken token = refreshTokenService.validateRefreshToken(expectedHash);

//        assertEquals(expectedHash, token.getTokenHash());
        assertThrows(RefreshTokenException.class, () ->  refreshTokenService.validateRefreshToken(rawToken));
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void validateRefreshToken_RevokedToken_RefreshTokenException() {
        String rawToken = refreshTokenService.createAndStoreRefreshToken(cu);
        String hashedToken = refreshTokenService.hashToken(rawToken);

        RefreshToken revokedToken = new RefreshToken(
                1L,
                hashedToken,
                user,
                Instant.now().plusMillis(604_800_000L),
                true,
                Instant.now()
        );


        when(refreshTokenRepository.findByTokenHash(hashedToken))
                .thenReturn(Optional.of(revokedToken));

        assertThrows(RefreshTokenException.class, () -> refreshTokenService.validateRefreshToken(rawToken));
    }

    @Test
    void validateRefreshToken_ExpiredToken_RefreshTokenException() {
        String rawToken = refreshTokenService.createAndStoreRefreshToken(cu);
        String hashedToken = refreshTokenService.hashToken(rawToken);

        RefreshToken revokedToken = new RefreshToken(
                1L,
                hashedToken,
                user,
                Instant.now().minusSeconds(10),
                false,
                Instant.now().minusSeconds(20)
        );


        when(refreshTokenRepository.findByTokenHash(hashedToken))
                .thenReturn(Optional.of(revokedToken));

        assertThrows(RefreshTokenException.class, () -> refreshTokenService.validateRefreshToken(rawToken));
    }

    @Test
    void validateRefreshToken_NullOrBlankToken_RefreshTokenException() {
        assertThrows(RefreshTokenException.class, () -> refreshTokenService.validateRefreshToken(""));

        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }
}
