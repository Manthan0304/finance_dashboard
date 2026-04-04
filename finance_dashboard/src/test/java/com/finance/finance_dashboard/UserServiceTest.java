package com.finance.finance_dashboard;

import com.finance.finance_dashboard.enums.UserRole;
import com.finance.finance_dashboard.enums.UserStatus;
import com.finance.finance_dashboard.exception.ResourceNotFoundException;
import com.finance.finance_dashboard.model.dto.UserDto;
import com.finance.finance_dashboard.model.dto.UserRegistrationDto;
import com.finance.finance_dashboard.model.entity.User;
import com.finance.finance_dashboard.repository.UserRepository;
import com.finance.finance_dashboard.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private UserRegistrationDto registrationDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        UUID userId = UUID.randomUUID();
        testUser = User.builder()
                .id(userId)
                .name("Test User")
                .email("test@example.com")
                .password("encodedPassword")
                .role(UserRole.ANALYST)
                .status(UserStatus.ACTIVE)
                .isDeleted(false)
                .build();

        registrationDto = UserRegistrationDto.builder()
                .name("Test User")
                .email("test@example.com")
                .password("password123")
                .role(UserRole.ANALYST)
                .build();
    }

    @Test
    void testRegisterUserSuccess() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserDto result = userService.registerUser(registrationDto);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        assertEquals(UserRole.ANALYST, result.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegisterUserEmailExists() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.registerUser(registrationDto));
    }

    @Test
    void testGetUserByIdSuccess() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));

        UserDto result = userService.getUserById(testUser.getId());

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
    }

    @Test
    void testGetUserByIdNotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(userId));
    }

    @Test
    void testDeleteUserSuccess() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.deleteUser(testUser.getId());

        verify(userRepository, times(1)).save(any(User.class));
        assertTrue(testUser.getIsDeleted());
    }
}
