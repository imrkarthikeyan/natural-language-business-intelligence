package com.dashboard.service;

import com.dashboard.dto.AuthDtos.*;
import com.dashboard.model.User;
import com.dashboard.repository.mysql.UserRepository;
import com.dashboard.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.BadCredentialsException;

@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthService(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
    public AuthResponse register(RegisterRequest r){
        if(users.existsByEmail(r.email())) throw new IllegalArgumentException("Email already registered");
        User u=new User(); u.setName(r.name());u.setEmail(r.email().toLowerCase());u.setPassword(encoder.encode(r.password()));u.setCompanyId(r.companyId());
        users.save(u);
        return new AuthResponse(jwt.generate(u.getEmail(),"USER"),u.getName(),u.getEmail(),u.getCompanyId());
    }
    public AuthResponse login(LoginRequest r){
        User u=users.findByEmail(r.email().toLowerCase()).orElseThrow(()->new BadCredentialsException("Invalid credentials"));
        if(!encoder.matches(r.password(),u.getPassword())) throw new BadCredentialsException("Invalid credentials");
        return new AuthResponse(jwt.generate(u.getEmail(),"USER"),u.getName(),u.getEmail(),u.getCompanyId());
    }
}
