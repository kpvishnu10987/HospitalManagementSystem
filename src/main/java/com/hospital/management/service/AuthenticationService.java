package com.hospital.management.service;

import java.util.Optional;

import com.hospital.management.model.User;

public interface AuthenticationService {

    Optional<User> login(String username, String password);

    User registerUser(User user);

    Optional<User> findByUsername(String username);
}
