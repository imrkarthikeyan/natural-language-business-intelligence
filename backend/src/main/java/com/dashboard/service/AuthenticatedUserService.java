package com.dashboard.service;

import com.dashboard.model.User;
import com.dashboard.repository.mysql.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedUserService {
    private final UserRepository users;
    public AuthenticatedUserService(UserRepository users){this.users=users;}
    public User currentUser(){
        String email=SecurityContextHolder.getContext().getAuthentication().getName();
        return users.findByEmail(email).orElseThrow(()->new IllegalStateException("Authenticated user not found"));
    }
}
