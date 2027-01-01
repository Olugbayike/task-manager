package com.olugbayike.taskManager.user.auth;

import com.olugbayike.taskManager.ApiErrorResponse;
import com.olugbayike.taskManager.exceptions.RefreshTokenException;
import com.olugbayike.taskManager.user.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Add new user",
            description = "adds a new user",
            responses = {
                    @ApiResponse(
                            responseCode = "201", description = "User added successfully",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema =  @Schema(implementation = UserResponseDto.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400", description = "Invalid request body",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> addUser(
            @Valid @RequestBody UserRegistrationDto dto
    ){
        UserResponseDto responseDto = userService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @Operation(
            summary = "Login to a user",
            description = "Logs you into the entered user",
            responses = {
                    @ApiResponse(
                            responseCode = "201", description = "User login successful",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema =  @Schema(implementation = AuthResponseDto.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400", description = "Invalid request body",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(
            @Valid @RequestBody UserLoginDto dto
    ) {
        AuthResponseDto response = userService.login(dto);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Refresh users access token",
            description = "Refreshes short lived access token using long lived refresh token",
            responses = {
                    @ApiResponse( responseCode = "200", description = "Access token refreshed successfully",
                            content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponseDto.class))
                    ),
                    @ApiResponse( responseCode = "400", description = "Bad request, revoked token, and expired token",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refreshTokens(
            @Valid @RequestBody RefreshTokenRequestDto request
    ) {
        AuthResponseDto response = userService.refreshTokens(request);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Logout user",
            description = "Logs out user by revoking long lived refresh token",
            responses = {
                    @ApiResponse( responseCode = "200", description = "Refresh token revoked successfully"),
                    @ApiResponse( responseCode = "400", description = "Bad request, revoked token, and expired token",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    @PostMapping("/logout")
    public ResponseEntity<Void> logout (
            @Valid @RequestBody RefreshTokenRequestDto request
    ) {
        userService.logout(request);
        return ResponseEntity.noContent().build();
    }
}
