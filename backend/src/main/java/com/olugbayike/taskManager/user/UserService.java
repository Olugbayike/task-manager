package com.olugbayike.taskManager.user;

import com.olugbayike.taskManager.user.auth.*;
import com.olugbayike.taskManager.exceptions.EmailFoundException;
import com.olugbayike.taskManager.exceptions.UsernameFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;
    private final RefreshTokenService refreshTokenService;

    public UserResponseDto register(UserRegistrationDto dto) {
        boolean emailExists = userRepository.existsByEmail(dto.getEmail());
        boolean usernameExists = userRepository.existsByUsername(dto.getUsername());
        if (emailExists) {
            throw new EmailFoundException();
        }
        if (usernameExists) {
            throw new UsernameFoundException();
        }

        User newUser = new User(
                dto.getUsername().trim(),
                passwordEncoder.encode(dto.getPassword()),
                dto.getEmail().trim().toLowerCase(),
                Role.USER
        );
        User savedUser = userRepository.save(newUser);

        return UserResponseDto.fromEntity(savedUser);
    }

    @Transactional
    public AuthResponseDto login(UserLoginDto dto) {
        Authentication authenticationRequest = UsernamePasswordAuthenticationToken
                .unauthenticated(dto.getEmail(), dto.getPassword());
        Authentication authenticationResponse = authenticationManager.authenticate(authenticationRequest);
        CustomUserDetails userDetails = (CustomUserDetails) authenticationResponse.getPrincipal();

        String accessToken = jwtService.generateToken(userDetails);
        String refreshToken = refreshTokenService.createAndStoreRefreshToken(userDetails);

        return new AuthResponseDto(
                accessToken,
                refreshToken,
                jwtService.getExpirationTime()
        );
    }

    @Transactional
    public AuthResponseDto refreshTokens(RefreshTokenRequestDto request) {
        RefreshTokenRotationResult refreshTokenRotationResult = refreshTokenService.rotateRefreshToken(request.refreshToken());
        String accessToken = jwtService.generateToken(new CustomUserDetails(refreshTokenRotationResult.savedToken().getUser()));

        return new AuthResponseDto(
                accessToken,
                refreshTokenRotationResult.newRawToken(),
                jwtService.getExpirationTime()
        );
    }

    @Transactional
    public void logout(RefreshTokenRequestDto request) {
        refreshTokenService.revokeRefreshToken(request.refreshToken());
    }

}
