package com.olugbayike.taskManager.user;


import org.aspectj.lang.annotation.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
    @BeforeEach
    void init() {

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
}
