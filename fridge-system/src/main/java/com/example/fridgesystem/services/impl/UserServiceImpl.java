package com.example.fridgesystem.services.impl;

import com.example.fridgesystem.models.Users;
import com.example.fridgesystem.repos.UserRepository;
import com.example.fridgesystem.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository users;

    @Override
    public Optional<Users> findById(Long id) {
        return users.findById(id);
    }

    @Override
    public Optional<Users> findByUsername(String username) {
        return users.findByUsername(username);
    }

    @Override
    public boolean existsByUsername(String username) {
        return users.existsByUsername(username);
    }
}
