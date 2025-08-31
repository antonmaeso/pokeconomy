package com.anton.shell;


import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.anton.core.auth.CurrentSession;
import com.anton.core.mapper.user.UserToSession;
import com.anton.core.repository.UserRepository;
import com.anton.exception.UserLoginException;
import com.anton.service.UserServiceInterface;
import com.anton.ui.TextUIInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;


@SpringBootTest(classes = {com.anton.ShellUiApplication.class})
@ActiveProfiles("test")
@Transactional
class UserCommandIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CurrentSession currentSession;

    @Autowired
    private UserServiceInterface userService;

    @Autowired
    UserCommand userCommand;


    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void createUser_shouldCreateUserInDatabase_andSetupSession() {
        // Given
        String username = "TestUser";

        // When
        String result = userCommand.createUser(username);

        // Then
        // Verify command output
        assertThat(result).contains("User " + username + " created and logged in successfully");

        var user = userRepository.findByUsername(username);
        assertThat(user).isPresent();
        assertThat(user.get().getUsername()).isEqualTo(username);

        // Verify session was set up
        assertThat(currentSession.isPresent()).isTrue();
        assertThat(currentSession.require().username()).isEqualTo(username);
    }

    @Test
    void login_shouldSetupSession_whenUserExists() {
        // Given
        String username = "ExistingUser";
        userService.createUser(username);
        currentSession.clear();

        // When
        String result = userCommand.login(username);

        // Then
        // Verify command output
        assertThat(result).contains("User " + username + " logged in successfully");

        // Verify session was set up
        assertThat(currentSession.isPresent()).isTrue();
        assertThat(currentSession.require().username()).isEqualTo(username);
    }

    @Test
    void login_shouldThrow_whenUserDoesNotExist() {
        String username = "NonExistentUser";

        var ex = assertThrows(UserLoginException.class,
            () -> userCommand.login(username));

        assertThat(ex).hasMessageContaining("User not found: " + username);
        assertThat(currentSession.isPresent()).isFalse();
    }

    @Test
    void createUser_shouldThrowException_whenUsernameAlreadyExists() {
        // Given
        String username = "DuplicateUser";
        userService.createUser(username);
        currentSession.clear(); // Clear any existing session

        // When/Then
        var ex = assertThrows(UserLoginException.class,
            () -> userCommand.createUser(username));

        // Verify exception message
        assertThat(ex).hasMessageContaining("User already exists: " + username);
    }

    @Test
    void createUser_shouldAllowEmptyUsername() {
        // Given
        String emptyUsername = "";

        // When
        String result = userCommand.createUser(emptyUsername);

        // Then
        // Verify command output
        assertThat(result).contains("User " + emptyUsername + " created and logged in successfully");

        // Verify user was created in database
        var user = userRepository.findByUsername(emptyUsername);
        assertThat(user).isPresent();
        assertThat(user.get().getUsername()).isEqualTo(emptyUsername);

        // Verify session was set up
        assertThat(currentSession.isPresent()).isTrue();
        assertThat(currentSession.require().username()).isEqualTo(emptyUsername);
    }

    @Test
    void login_shouldThrowException_whenUsernameIsEmpty() {
        // Given
        String emptyUsername = "";

        // When/Then
        var ex = assertThrows(UserLoginException.class,
            () -> userCommand.login(emptyUsername));

        // Verify exception was thrown
        assertThat(ex).isNotNull();
    }

}
