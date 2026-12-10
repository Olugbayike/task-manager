package com.olugbayike.taskManager.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserLoginDto {

    @Email(message = "Please provide a valid email address.")
    @NotBlank(message = "Email can't be left blank.")
    private String email;

    @NotBlank(message = "Password can't be left blank.")
    private String password;
}
