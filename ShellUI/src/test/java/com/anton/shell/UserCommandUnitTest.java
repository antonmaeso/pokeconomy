package com.anton.shell;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.anton.core.auth.CurrentSession;
import com.anton.core.auth.Session;
import com.anton.core.mapper.user.UserToSession;
import com.anton.core.model.User;
import com.anton.service.UserServiceInterface;
import com.anton.ui.TextUIInterface;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserCommandUnitTest {

    @Mock
    private UserServiceInterface userService;

    @Mock
    private UserToSession userToSession;

    @Mock
    private CurrentSession currentSession;

    @Mock
    private TextUIInterface textUI;

    @Test
    void createUser_createsUser_mapsToSession_setsCurrentSession_returnsSuccessMessage() {
        // Arrange
        User returnedUser = new User(null, "ash");     // the exact instance we'll return
        Session mappedSession = new Session("ash");    // whatever your Session ctor is

        when(userService.createUser("ash")).thenReturn(returnedUser);
        when(userToSession.map(returnedUser)).thenReturn(mappedSession);
        when(textUI.success("User %s created and logged in successfully.", "ash")).thenReturn("User ash created and logged in successfully.");

        UserCommand cmd = new UserCommand(currentSession, userService, userToSession, textUI);

        String result = cmd.createUser("ash");

        InOrder inOrder = inOrder(userService, userToSession, currentSession);
        inOrder.verify(userService).createUser("ash");
        inOrder.verify(userToSession).map(returnedUser);
        inOrder.verify(currentSession).set(mappedSession);

        assertThat(result).isEqualTo("User ash created and logged in successfully.");
    }

    @Test
    void login_fetchesUser_mapsToSession_setsCurrentSession_returnsSuccessMessage() {
        // Arrange
        User returnedUser = new User(null, "ash");
        Session mappedSession = new Session("ash");

        when(userService.get("ash")).thenReturn(returnedUser);
        when(userToSession.map(returnedUser)).thenReturn(mappedSession);
        when(textUI.success("User %s logged in successfully.", "ash")).thenReturn("User ash logged in successfully.");

        UserCommand cmd = new UserCommand(currentSession, userService, userToSession, textUI);

        String result = cmd.login("ash");

        InOrder inOrder = inOrder(userService, userToSession, currentSession);
        inOrder.verify(userService).get("ash");
        inOrder.verify(userToSession).map(returnedUser);
        inOrder.verify(currentSession).set(mappedSession);

        assertThat(result).isEqualTo("User ash logged in successfully.");
    }

    @Test
    void login_userNotFound_throwsRuntimeException() {
        when(userService.get("ash")).thenThrow(new RuntimeException("User not found: ash"));

        UserCommand cmd = new UserCommand(currentSession, userService, userToSession, textUI);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            cmd.login("ash");
        });

        assertThat(ex.getMessage()).isEqualTo("User not found: ash");
        verify(userService).get("ash");

    }
}
