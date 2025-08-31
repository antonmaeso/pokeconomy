package com.anton.service;

import com.anton.core.model.User;
import com.anton.core.repository.UserRepository;
import com.anton.exception.UserLoginException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private static final String TEST_USERNAME = "testUser";

    @BeforeEach
    void setUp() {
        testUser = new User(TEST_USERNAME);
    }

    @Test
    void createUser_ValidUsername_ReturnsUser() {
        // Arrange
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        User result = userService.createUser(TEST_USERNAME);

        // Assert
        assertNotNull(result);
        assertEquals(TEST_USERNAME, result.getUsername());
        verify(userRepository).findByUsername(TEST_USERNAME);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_ExistingUsername_ThrowsUserLoginException() {
        // Arrange
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act & Assert
        UserLoginException exception = assertThrows(UserLoginException.class, () -> {
            userService.createUser(TEST_USERNAME);
        });

        assertEquals("User already exists: " + TEST_USERNAME, exception.getMessage());
        verify(userRepository).findByUsername(TEST_USERNAME);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_NullUsername_CreatesUserWithNullName() {
        // Arrange
        User nullNameUser = new User(null);
        when(userRepository.findByUsername(null)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(nullNameUser);

        // Act
        User result = userService.createUser(null);

        // Assert
        assertNotNull(result);
        assertNull(result.getUsername());
        verify(userRepository).findByUsername(null);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_EmptyUsername_CreatesUserWithEmptyName() {
        // Arrange
        String emptyUsername = "";
        User emptyNameUser = new User(emptyUsername);
        when(userRepository.findByUsername(emptyUsername)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(emptyNameUser);

        // Act
        User result = userService.createUser(emptyUsername);

        // Assert
        assertNotNull(result);
        assertEquals(emptyUsername, result.getUsername());
        verify(userRepository).findByUsername(emptyUsername);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_LongUsername_CreatesUserWithLongName() {
        // Arrange
        String longUsername = "a".repeat(101); // Exceeds the 100 character limit
        User longNameUser = new User(longUsername);
        when(userRepository.findByUsername(longUsername)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(longNameUser);

        // Act
        User result = userService.createUser(longUsername);

        // Assert
        assertNotNull(result);
        assertEquals(longUsername, result.getUsername());
        verify(userRepository).findByUsername(longUsername);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void get_ExistingUsername_ReturnsUser() {
        // Arrange
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        User result = userService.get(TEST_USERNAME);

        // Assert
        assertNotNull(result);
        assertEquals(TEST_USERNAME, result.getUsername());
        verify(userRepository).findByUsername(TEST_USERNAME);
    }

    @Test
    void get_NonExistingUsername_ThrowsUserLoginException() {
        // Arrange
        String nonExistingUsername = "nonExistingUser";
        when(userRepository.findByUsername(nonExistingUsername)).thenReturn(Optional.empty());

        // Act & Assert
        UserLoginException exception = assertThrows(UserLoginException.class, () -> {
            userService.get(nonExistingUsername);
        });

        assertEquals("User not found: " + nonExistingUsername, exception.getMessage());
        verify(userRepository).findByUsername(nonExistingUsername);
    }

    @Test
    void get_NullUsername_ThrowsUserLoginException() {
        // Arrange
        when(userRepository.findByUsername(null)).thenReturn(Optional.empty());

        // Act & Assert
        UserLoginException exception = assertThrows(UserLoginException.class, () -> {
            userService.get(null);
        });

        assertEquals("User not found: null", exception.getMessage());
        verify(userRepository).findByUsername(null);
    }

    @Test
    void get_EmptyUsername_ReturnsUserIfExists() {
        // Arrange
        String emptyUsername = "";
        User emptyNameUser = new User(emptyUsername);
        when(userRepository.findByUsername(emptyUsername)).thenReturn(Optional.of(emptyNameUser));

        // Act
        User result = userService.get(emptyUsername);

        // Assert
        assertNotNull(result);
        assertEquals(emptyUsername, result.getUsername());
        verify(userRepository).findByUsername(emptyUsername);
    }
}
