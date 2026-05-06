package com.example.banking_api.service;

import com.example.banking_api.dto.CreateUserRequest;
import com.example.banking_api.dto.UserResponse;
import com.example.banking_api.entity.UserEntity;
import com.example.banking_api.exception.BadRequestException;
import com.example.banking_api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("User with email " + email + " already exists");
        }

        UserEntity user = new UserEntity(request.name().trim(), email);
        UserEntity savedUser = userRepository.save(user);
        return UserResponse.from(savedUser);
    }
}
