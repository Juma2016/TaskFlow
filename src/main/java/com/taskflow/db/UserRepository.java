package com.taskflow.db;

import java.util.List;
import java.util.Optional;

import com.taskflow.model.User;

public interface UserRepository {
    Optional<User> findByUsername(String username);
    User createUser(String username, String password, String role);
    boolean updatePassword(String username, String newPassword);
    List<User> findAllUsers();
}