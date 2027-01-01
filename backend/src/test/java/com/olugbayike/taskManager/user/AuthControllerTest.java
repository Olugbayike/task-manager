package com.olugbayike.taskManager.user;


import com.olugbayike.taskManager.configs.JwtAuthenticationFilter;
import com.olugbayike.taskManager.exceptions.RefreshTokenException;
import com.olugbayike.taskManager.user.auth.*;
import com.olugbayike.taskManager.exceptions.EmailFoundException;
import com.olugbayike.taskManager.exceptions.UsernameFoundException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private static final UserRegistrationDto userRegistrationDto = new UserRegistrationDto(
            "john",
            "john@example.com",
            "JohnDoes"
    );

    @MockitoBean
    private JWTService jwtService;

    @MockitoBean
    private RefreshTokenService refreshTokenService;

    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private RefreshTokenRepository refreshTokenRepository;

    private static Stream<RefreshTokenException> invalidRefreshTokenExceptions() {
        return Stream.of(
                new RefreshTokenException("Refresh token not found"),
                new RefreshTokenException("Refresh token expired"),
                new RefreshTokenException("Refresh token revoked")
        );
    }

    @BeforeEach
    void setUp() {
        SecretKey signingKey = Jwts.SIG.HS512.key().build();
        String token = Encoders.BASE64.encode(signingKey.getEncoded());
//        token = "11d86951ec0365419e90b82d3770df1aebea1acbd9bcffaa39c95141bffbbf4319ff7d9e36799897d5db60d2804508b4c25668c5c23dc351eba7d745d5d5339a".trim();
        long jwtExpiration = 3600000L; // 1 hour
        jwtService = new JWTService(token, jwtExpiration);
    }

    @Test
    void addUser_WhenEmailExists_ReturnEmailFoundException() throws Exception{
        when(userService.register(any(UserRegistrationDto.class)))
                .thenThrow(new EmailFoundException());

        mockMvc.perform(post("/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                        "username": "john",
                                        "email": "john@example.com",
                                        "password": "JohnDoes"
                                    }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").value("Email already exists."));

        verify(userService).register(any(UserRegistrationDto.class));
    }

    @Test
    void addUser_WhenUsernameExists_ReturnUsernameFoundException() throws Exception{
        when(userService.register(any(UserRegistrationDto.class)))
                .thenThrow(new UsernameFoundException());

        mockMvc.perform(post("/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                        "username": "john",
                                        "email": "john@example.com",
                                        "password": "JohnDoes"
                                    }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").value("Username already exists."));

        verify(userService).register(any(UserRegistrationDto.class));
    }

    @Test
    void addUser_WhenValid_ReturnCreated() throws Exception {
        when(userService.register(any(UserRegistrationDto.class)))
                .thenReturn(new UserResponseDto(
                        1L,
                        userRegistrationDto.getUsername(),
                        userRegistrationDto.getEmail(),
                        Role.USER,
                        LocalDateTime.now()
                ));

        mockMvc.perform(post("/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "username": "john",
                            "email": "john@example.com",
                            "password": "JohnDoes"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("john"))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(userService).register(any(UserRegistrationDto.class));
    }

    @Test
    void addUser_WhenUsernameBlank_ReturnBadRequest() throws Exception {
        mockMvc.perform(post("/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "username": "",
                            "email": "john@example.com",
                            "password": "JohnDoes"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("Username can't be left blank"))
                .andExpect(jsonPath("$.errors[0].field").value("username"));

        verify(userService, never()).register(any(UserRegistrationDto.class));
    }

    @Test
    void addUser_WhenInvalidEmail_ReturnBadRequest() throws Exception {
        mockMvc.perform(post("/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "username": "john",
                            "email": "john",
                            "password": "JohnDoes"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("email"))
                .andExpect(jsonPath("$.errors[0].message").value("must be a well-formed email address"));

        verify(userService, never()).register(any(UserRegistrationDto.class));
    }

    @Test
    void addUser_WhenPasswordShorterThan8Chars_ReturnBadRequest() throws Exception {
        mockMvc.perform(post("/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "username": "john",
                            "email": "john@example.com",
                            "password": ""
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("Password must be between 8 and 72 characters"))
                .andExpect(jsonPath("$.errors[0].field").value("password"))
                .andExpect(jsonPath("$.errors[1].message").value("Password can't be left blank"))
                .andExpect(jsonPath("$.errors[1].field").value("password"));

        verify(userService, never()).register(any(UserRegistrationDto.class));
    }

    @Test
    void login_ValidLoginCredentials_ReturnOk() throws Exception {
        when(userService.login(any(UserLoginDto.class)))
                .thenReturn(new AuthResponseDto(
                        "dummy-token",
                        "dummy-refresh-token",
                        3000L
                ));
        mockMvc.perform(post("/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                "email": "john@email.com",
                                "password": "JohnDoes"
                            }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresIn").value("3000"))
                .andExpect(jsonPath("$.token").value("dummy-token"));

        verify(userService).login(any(UserLoginDto.class));
    }

    @Test
    void login_BlankEmail_ReturnBadRequest() throws Exception {
        when(userService.login(any(UserLoginDto.class)))
                .thenReturn(new AuthResponseDto(
                        "dummy-token",
                        "dummy-refresh-token",
                        3000L
                ));
        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "",
                                "password": "JohnDoes"
                            }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("Email can't be left blank."));
//                .andExpect(jsonPath("$.expiresIn").value("3000"))
//                .andExpect(jsonPath("$.token").value("dummy-token"));

        verify(userService, never()).login(any(UserLoginDto.class));
    }

    @Test
    void login_InvalidEmail_ReturnsBadRequest() throws Exception {
        when(userService.login(any(UserLoginDto.class)))
                .thenReturn(new AuthResponseDto(
                        "dummy-token",
                        "dummy-refresh-token",
                        3000L
                ));
        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "john.com",
                                "password": "JohnDoes"
                            }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("Please provide a valid email address."));
//                .andExpect(jsonPath("$.expiresIn").value("3000"))
//                .andExpect(jsonPath("$.token").value("dummy-token"));

        verify(userService, never()).login(any(UserLoginDto.class));
    }

    @Test
    void login_BlankPassword_ReturnBadRequest() throws Exception {
        when(userService.login(any(UserLoginDto.class)))
                .thenReturn(new AuthResponseDto(
                        "dummy-token",
                        "dummy-refresh-token",
                        3000L
                ));
        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "john@email.com",
                                "password": ""
                            }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("Password can't be left blank."));
//                .andExpect(jsonPath("$.expiresIn").value("3000"))
//                .andExpect(jsonPath("$.token").value("dummy-token"));

        verify(userService, never()).login(any(UserLoginDto.class));
    }

    @Test
    void refreshToken_ValidRefreshToken_Returns200Ok() throws Exception {
        when(userService.refreshTokens(any(RefreshTokenRequestDto.class)))
                .thenReturn(new AuthResponseDto(
                        "dummy-token",
                        "dummy-refresh-token",
                        3000L
                ));

        mockMvc.perform(post("/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "refreshToken" : "dummy-refresh-token"
                        }
                        """))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("dummy-token"))
                .andExpect(jsonPath("$.refreshToken").value("dummy-refresh-token"))
                .andExpect(jsonPath("$.expiresIn").value(3000));
    }

    @Test
    void refreshToken_MissingRequestBody_BadRequest() throws Exception {
//        when(userService.refreshTokens(any(RefreshTokenRequestDto.class)))
//                .thenReturn(new AuthResponseDto(
//                        "dummy-token",
//                        "dummy-refresh-token",
//                        3000L
//                ));

        mockMvc.perform(post("/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        """))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void refreshToken_BlankRefreshToken_BadRequest() throws Exception {
        when(userService.refreshTokens(any(RefreshTokenRequestDto.class)))
                .thenReturn(new AuthResponseDto(
                        "dummy-token",
                        "dummy-refresh-token",
                        3000L
                ));

        mockMvc.perform(post("/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "refreshToken" : ""
                        }
                        """))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void refreshToken_UnknownRefreshToken_BadRequest() throws Exception {
        when(userService.refreshTokens(any(RefreshTokenRequestDto.class)))
                .thenThrow(new RefreshTokenException("Invalid or expired refresh token."));

        mockMvc.perform(post("/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "refreshToken" : "refresh-token"
                        }
                        """))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void logout_ValidRefreshToken_ReturnNoContent() throws Exception {
        doNothing().when(userService).logout(any(RefreshTokenRequestDto.class));

        mockMvc.perform(post("/v1/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                           "refreshToken" : "pseudo-token"
                        }
                        """))
                .andExpect(status().isNoContent());

        verify(userService).logout(any(RefreshTokenRequestDto.class));
//        verify(refreshTokenService).revokeRefreshToken(anyString());
    }


    @ParameterizedTest
    @MethodSource("invalidRefreshTokenExceptions")
    void logout_InvalidRefreshToken_ReturnRefreshTTokenException() throws Exception {
        doThrow(new RefreshTokenException("Invalid or expired refresh token."))
                .when(userService)
                .logout(any(RefreshTokenRequestDto.class));

        mockMvc.perform(post("/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                           "refreshToken" : "pseudo-token"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andDo(print());

        verify(userService).logout(any(RefreshTokenRequestDto.class));
    }

    @Test
    void logout_MissingRequestBody_ReturnBadRequest() throws Exception {
        doNothing().when(userService).logout(any(RefreshTokenRequestDto.class));

        mockMvc.perform(post("/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

//        verify(userService).logout(any(RefreshTokenRequestDto.class));
    }

    @Test
    void logout_BlankRefreshToken_ReturnBadRequest() throws Exception {
        doNothing().when(userService).logout(any(RefreshTokenRequestDto.class));

        mockMvc.perform(post("/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "refreshToken" : ""
                                }
                                """))
                .andExpect(status().isBadRequest());

//        verify(userService).logout(any(RefreshTokenRequestDto.class));
    }
}
