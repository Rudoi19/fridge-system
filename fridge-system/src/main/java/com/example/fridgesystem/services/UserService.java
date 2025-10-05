package com.example.fridgesystem.services;

import com.example.fridgesystem.models.Users;

import java.util.Optional;

public interface UserService {
    Optional<Users> findById(Long id);
    Optional<Users> findByUsername(String username);
    boolean existsByUsername(String username);
}
