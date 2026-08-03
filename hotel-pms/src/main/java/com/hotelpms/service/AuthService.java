package com.hotelpms.service;

import com.hotelpms.dto.AuthResponse;
import com.hotelpms.dto.LoginRequest;
import com.hotelpms.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
