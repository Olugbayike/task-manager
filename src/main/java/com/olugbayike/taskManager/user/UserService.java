package com.olugbayike.taskManager.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponseDto register(UserRegistrationDto dto) {
        boolean emailExists = userRepository.existsByEmail(dto.getEmail());
        boolean usernameExists = userRepository.existsByUsername(dto.getUsername());
        User newUser;
        if (emailExists) {
            throw new EmailFoundException();
        }
        if (usernameExists) {
            throw new UsernameFoundException();
        }

        newUser = new User(
                dto.getUsername().trim(),
                passwordEncoder.encode(dto.getPassword()),
                dto.getEmail().trim().toLowerCase(),
                Role.USER
        );
        User savedUser = userRepository.save(newUser);

        return UserResponseDto.fromEntity(savedUser);
    }
}
