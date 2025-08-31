package com.anton.shell;

import com.anton.core.auth.CurrentSession;
import com.anton.core.auth.Session;
import com.anton.core.mapper.user.UserToSession;
import com.anton.core.model.User;
import com.anton.service.UserServiceInterface;
import com.anton.ui.TextUIInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.shell.command.annotation.Command;

@Command(group = "user", description = "Commands to interact with the user")
@RequiredArgsConstructor
public class UserCommand
{

    private final CurrentSession currentSession;
    private final UserServiceInterface userService;
    private final UserToSession userToSession;
    private final TextUIInterface textUI;

    @Command(command = "create-user", description = "Create a new user and log in")
    public String createUser(String username)
    {
        User user = userService.createUser(username);
        Session session = userToSession.map(user);
        currentSession.set(session);
        return textUI.success("User %s created and logged in successfully.", username);
    }

    @Command(command = "login", description = "Log in as an existing user")
    public String login(String username)
    {
        User user = userService.get(username);
        Session session = userToSession.map(user);
        currentSession.set(session);
        return textUI.success("User %s logged in successfully.", username);
    }
}
