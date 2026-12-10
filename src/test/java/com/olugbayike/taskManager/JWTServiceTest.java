package com.olugbayike.taskManager;


import com.olugbayike.taskManager.user.CustomUserDetails;
import com.olugbayike.taskManager.user.Role;
import com.olugbayike.taskManager.user.User;
import com.olugbayike.taskManager.user.UserRepository;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.SecretKey;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JWTServiceTest {

    @Mock
    private UserRepository userRepository;
    private JWTService jwtService;
    private long jwtExpiration;
    User savedUser;
    User testUser;
    String token;

    @BeforeEach
    void setUp() {
        SecretKey signingKey = Jwts.SIG.HS512.key().build();
        token = "11d86951ec0365419e90b82d3770df1aebea1acbd9bcffaa39c95141bffbbf4319ff7d9e36799897d5db60d2804508b4c25668c5c23dc351eba7d745d5d5339a".trim();
        jwtExpiration = 3600000L; // 1 hour
        jwtService = new JWTService(token, jwtExpiration);

        savedUser = new User(
                1L,
                "john",
                "JohnDoes",
                "john@example.com",
                Role.USER,
                LocalDateTime.now(),
                List.of()
        );

        testUser = new User(
                2L,
                "jane",
                "JaneDoes",
                "jane@example.com",
                Role.USER,
                LocalDateTime.now(),
                List.of()
        );
    }

    @Test
    void generateToken_ReturnsNonEmptyJWTString() {
        // Arrange: Instantiate the real object instead of mocking
//        when(userRepository.save(any(User.class)))
//                .thenReturn(savedUser);
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);

        // Act
        String response = jwtService.generateToken(userDetails);

        // Assert
        assertNotNull(response);
        assertFalse(response.isEmpty());
    }

    @Test
    void extractUserID_returnsCorrectId() {
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);

        System.out.println(token = jwtService.generateToken(userDetails));

        String id = jwtService.extractUserID(token);
        assertEquals("1",id);
    }

    @Test
    void extractExpirationDate_ReturnExpirationDate() {
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);

        System.out.println(token = jwtService.generateToken(userDetails));

        Long exp = jwtService.getExpirationTime();
        System.out.println(exp);

        assertEquals(3600000L, exp);
    }

    @Test
    void isTokenValid_IsValidUser_ReturnsTrue() {
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);

        System.out.println(token = jwtService.generateToken(userDetails));

        boolean isValid = jwtService.isTokenValid(token, userDetails);

        assertTrue(isValid);
    }

    @Test
    void isTokenValid_IsInvalidUser_ReturnsFalse() {
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);
        CustomUserDetails testUserDetails = new CustomUserDetails(testUser);

        System.out.println(token = jwtService.generateToken(userDetails));

        boolean isValid = jwtService.isTokenValid(token, testUserDetails);

        assertFalse(isValid);
    }

    @Test
    void isTokenExpired_IsExpired_ReturnsFalse() {
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);

        System.out.println(token = jwtService.generateToken(userDetails));

        boolean isExpired = jwtService.isTokenExpired(token);
        assertFalse(isExpired);
    }
}
