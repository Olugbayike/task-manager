package com.olugbayike.taskManager.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
public class UserRegistrationDto {
    @NotBlank(message = "Username can't be left blank")
    @Size(min = 2, max = 50,
            message = "Username must be between 2 and 50 characters")
    private String username;

    @NotBlank(message = "Email can't be left blank")
    @Size(max = 254, message = "Email is more than 254 characters")
    @Email
    private String email;

    @NotBlank(message = "Password can't be left blank")
    @Size(min = 8, max = 72,
            message = "Password must be between 8 and 72 characters")
    private String password;
}
