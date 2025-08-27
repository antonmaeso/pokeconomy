package com.anton.core.mapper.user;

import com.anton.core.auth.Session;
import com.anton.core.model.User;
import org.springframework.stereotype.Component;

@Component
public class DefaultUserToSessionMapper implements UserToSession
{
    @Override
    public Session map(User user) {
        return new Session(user.getUsername());
    }
}
