package com.olugbayike.taskManager.user;

import com.olugbayike.taskManager.SecurityConfig;
import org.aspectj.lang.annotation.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private UserService userService;

//    @InjectMocks
//    private CustomUserDetailsService customUserDetailsService;

    private User savedUser;

    @BeforeEach
    void init() {
        savedUser = new User(
                "john",
                "JohnDoes",
                "john@example.com",
                Role.USER
        );
    }

    @Test
    void register_WhenValidDetails_EncodesPassword() {
        when(userRepository.existsByEmail("john@example.com"))
                .thenReturn(false);

        when(userRepository.existsByUsername("john"))
                .thenReturn(false);

        when(passwordEncoder.encode("JohnDoes"))
                .thenReturn("This-Is-A-Mock-Encoder");

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        userService.register(new UserRegistrationDto(
                "john",
                "john@example.com",
                "JohnDoes"
        ));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        assertEquals("This-Is-A-Mock-Encoder", userCaptor.getValue().getPassword());

        verify(passwordEncoder).encode("JohnDoes");

        assertNotEquals(
                "JohnDoes",
                userCaptor.getValue().getPassword()
        );
    }

    @Test
    void login_WhenSuccessful_ReturnUser() {
        UserDetails expectedUser = new CustomUserDetails(
                new User(
                        "john",
                        "JohnDoes",
                        "john@email.com",
                        Role.USER
                )
        );
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(expectedUser, null));

        UserDetails user = userService.login(new UserLoginDto(
                "john@email.com",
                "JohnDoes"
        ));

        assertEquals( "john@email.com", user.getUsername());
        assertEquals( "JohnDoes", user.getPassword());

        assertTrue(user.getAuthorities().contains(
                new SimpleGrantedAuthority("ROLE_USER")
        ));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void login_WhenUnsuccessful_ReturnAuthenticationException() {
        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(AuthenticationException.class, () ->
                userService.login(new UserLoginDto(
                        "john@email.com",
                        "JohnDoes"
                ))
        );

    }
}
