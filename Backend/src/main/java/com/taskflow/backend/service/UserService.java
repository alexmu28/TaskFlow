package com.taskflow.backend.service;

import com.taskflow.backend.model.User;
import com.taskflow.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(String name) {
        return userRepository.save(new User(name));
    }

    public List<User> getUsers() {
        return userRepository.findAll();
    }
}