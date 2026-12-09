package com.olugbayike.taskManager.user;

import lombok.AllArgsConstructor;
import org.apache.coyote.Request;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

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

    public UserDetails login(UserLoginDto dto) {
        Authentication authenticationRequest = UsernamePasswordAuthenticationToken
                .unauthenticated(dto.getEmail(), dto.getPassword());
        Authentication authenticationResponse = authenticationManager.authenticate(authenticationRequest);
        return (UserDetails) authenticationResponse.getPrincipal();
    }

}
