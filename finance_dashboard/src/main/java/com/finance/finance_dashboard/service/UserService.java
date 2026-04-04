package com.finance.finance_dashboard.service;

import com.finance.finance_dashboard.enums.UserRole;
import com.finance.finance_dashboard.enums.UserStatus;
import com.finance.finance_dashboard.exception.ResourceNotFoundException;
import com.finance.finance_dashboard.exception.UnauthorizedException;
import com.finance.finance_dashboard.model.dto.JwtAuthResponse;
import com.finance.finance_dashboard.model.dto.LoginDto;
import com.finance.finance_dashboard.model.dto.UserDto;
import com.finance.finance_dashboard.model.dto.UserRegistrationDto;
import com.finance.finance_dashboard.model.entity.User;
import com.finance.finance_dashboard.repository.UserRepository;
import com.finance.finance_dashboard.security.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * Register a new user - ADMIN only
     */
    @Transactional
    public UserDto registerUser(UserRegistrationDto registrationDto) {
        log.info("Registering new user with email: {}", registrationDto.getEmail());

        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .name(registrationDto.getName())
                .email(registrationDto.getEmail())
                .password(passwordEncoder.encode(registrationDto.getPassword()))
                .role(registrationDto.getRole() != null ? registrationDto.getRole() : UserRole.VIEWER)
                .status(UserStatus.ACTIVE)
                .isDeleted(false)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with id: {}", savedUser.getId());

        return mapToUserDto(savedUser);
    }

    /**
     * Login user and return JWT token
     */
    public JwtAuthResponse login(LoginDto loginDto) {
        log.info("Login attempt for email: {}", loginDto.getEmail());

        User user = userRepository.findActiveByEmail(loginDto.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.getStatus().equals(UserStatus.ACTIVE)) {
            throw new UnauthorizedException("User account is inactive");
        }

        if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        String accessToken = jwtTokenProvider.generateTokenFromEmail(
                user.getEmail(), 
                user.getRole().toString(),
                user.getName()
        );

        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail());

        log.info("User logged in successfully: {}", loginDto.getEmail());

        return JwtAuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole())
                .build();
    }

    /**
     * Get user by ID
     */
    public UserDto getUserById(UUID userId) {
        log.debug("Fetching user with id: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getIsDeleted()) {
            throw new ResourceNotFoundException("User not found");
        }

        return mapToUserDto(user);
    }

    /**
     * Get all users with pagination
     */
    public Page<UserDto> getAllUsers(Pageable pageable) {
        log.debug("Fetching all users with pagination");
        return userRepository.findAllActive(pageable)
                .map(this::mapToUserDto);
    }

    /**
     * Update user
     */
    @Transactional
    public UserDto updateUser(UUID userId, UserRegistrationDto updateDto) {
        log.info("Updating user with id: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getIsDeleted()) {
            throw new ResourceNotFoundException("User not found");
        }

        if (updateDto.getName() != null && !updateDto.getName().isBlank()) {
            user.setName(updateDto.getName());
        }

        if (updateDto.getPassword() != null && !updateDto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(updateDto.getPassword()));
        }

        if (updateDto.getRole() != null) {
            user.setRole(updateDto.getRole());
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully with id: {}", userId);

        return mapToUserDto(updatedUser);
    }

    /**
     * Update user status
     */
    @Transactional
    public UserDto updateUserStatus(UUID userId, UserStatus status) {
        log.info("Updating user status for id: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getIsDeleted()) {
            throw new ResourceNotFoundException("User not found");
        }

        user.setStatus(status);
        User updatedUser = userRepository.save(user);

        log.info("User status updated successfully for id: {}", userId);
        return mapToUserDto(updatedUser);
    }

    /**
     * Soft delete user
     */
    @Transactional
    public void deleteUser(UUID userId) {
        log.info("Deleting user with id: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setIsDeleted(true);
        userRepository.save(user);

        log.info("User soft deleted successfully with id: {}", userId);
    }

    /**
     * Get user by email
     */
    public User getUserByEmail(String email) {
        return userRepository.findActiveByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    /**
     * Map User entity to UserDto
     */
    private UserDto mapToUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
