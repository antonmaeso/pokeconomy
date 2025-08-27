package com.anton.core.mapper.user;

import com.anton.core.auth.Session;
import com.anton.core.model.User;

public interface UserToSession
{
    Session map(User user);

}
