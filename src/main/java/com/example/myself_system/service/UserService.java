package com.example.myself_system.service;
import com.example.myself_system.dto.LoginRequest;
import com.example.myself_system.dto.RegisterRequest;
import com.example.myself_system.entity.User;

public interface UserService {
    User register(RegisterRequest request);
    User login(LoginRequest request);
    User getById(long id);
}
