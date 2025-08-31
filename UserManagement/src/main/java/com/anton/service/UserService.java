package com.anton.service;

import com.anton.core.model.User;
import com.anton.core.repository.UserRepository;
import com.anton.exception.UserLoginException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService implements UserServiceInterface
{

    private final UserRepository userRepository;

    public User createUser(String username){
        if(username == null || username.isEmpty()) {
            throw new UserLoginException("Username cannot be null or "
                + "empty");
        }
        if(userRepository.findByUsername(username).isPresent()){
            throw new UserLoginException("User already exists: " + username);
        }
        User user = new User(username);
        userRepository.save(user);
        return user;
    }

    public User get(String username){
        return userRepository.findByUsername(username)
            .orElseThrow(() ->
                new UserLoginException("User not found: " + username)
            );
    }

}
