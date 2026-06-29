package com.nutribite.service;

import com.nutribite.dto.UserDTO;
import com.nutribite.model.User;
import com.nutribite.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for user-related operations.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;

    /**
     * Register a new user.
     */
    public UserDTO registerUser(String email, String password, String firstName, String lastName, String phone, String address) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setAddress(address);
        user.setRole(User.UserRole.CUSTOMER);

        User savedUser = userRepository.save(user);
        return UserDTO.fromEntity(savedUser);
    }

    /**
     * Authenticate user with email and password.
     */
    public Optional<UserDTO> authenticateUser(String email, String password) {
        return userRepository.findByEmail(email)
            .filter(user -> BCrypt.checkpw(password, user.getPassword()))
            .map(UserDTO::fromEntity);
    }

    /**
     * Get user by ID.
     */
    public Optional<UserDTO> getUserById(Long id) {
        return userRepository.findById(id)
            .map(UserDTO::fromEntity);
    }

    /**
     * Get user by email.
     */
    public Optional<UserDTO> getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .map(UserDTO::fromEntity);
    }

    /**
     * Update user profile.
     */
    public UserDTO updateUser(Long id, String firstName, String lastName, String phone, String address) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setAddress(address);

        User updatedUser = userRepository.save(user);
        return UserDTO.fromEntity(updatedUser);
    }
}

