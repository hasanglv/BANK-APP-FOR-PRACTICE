package com.banking.bank_app.service.impl;

import com.banking.bank_app.dto.AuthResponse;
import com.banking.bank_app.dto.LoginRequest;
import com.banking.bank_app.dto.RegisterRequest;
import com.banking.bank_app.dto.TokenRefreshResponse;
import com.banking.bank_app.entity.Account;
import com.banking.bank_app.entity.RefreshToken;
import com.banking.bank_app.entity.User;
import com.banking.bank_app.entity.enums.Role;
import com.banking.bank_app.exception.RefreshTokenNotFoundException;
import com.banking.bank_app.exception.UsernameAlreadyExistsException;
import com.banking.bank_app.repository.RefreshTokenRepository;
import com.banking.bank_app.repository.UserRepository;
import com.banking.bank_app.security.JwtUtil;
import com.banking.bank_app.service.AuthService;
import com.banking.bank_app.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new UsernameAlreadyExistsException("Username already taken: " + request.username());
        }

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));

        Role role = "ADMIN".equalsIgnoreCase(request.role()) ? Role.ADMIN : Role.USER;
        user.setRole(role);

        Account account = new Account();
        account.setBalance(BigDecimal.ZERO);
        account.setUser(user);
        user.setAccount(account);

        userRepository.save(user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        String accessToken = jwtUtil.generateToken(request.username());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(request.username());
        return new AuthResponse(accessToken,refreshToken.getToken());
    }

    @Override
    @Transactional
    public TokenRefreshResponse refreshToken(String requestRefreshToken) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(requestRefreshToken)
                .orElseThrow(() -> new RefreshTokenNotFoundException("Refresh token not found", HttpStatus.UNAUTHORIZED));

        refreshTokenService.verifyExpiration(refreshToken);
        String username = refreshToken.getUser().getUsername();
        String newAccessToken = jwtUtil.generateToken(username);
        return new TokenRefreshResponse(newAccessToken,refreshToken.getToken());
    }
}