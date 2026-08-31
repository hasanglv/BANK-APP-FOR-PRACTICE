package com.banking.bank_app.service;

import com.banking.bank_app.dto.AuthResponse;
import com.banking.bank_app.dto.LoginRequest;
import com.banking.bank_app.dto.RegisterRequest;
import com.banking.bank_app.dto.TokenRefreshResponse;

public interface AuthService {
    void register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    TokenRefreshResponse refreshToken(String refreshToken);
}