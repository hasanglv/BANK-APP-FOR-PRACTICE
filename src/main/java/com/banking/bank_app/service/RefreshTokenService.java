package com.banking.bank_app.service;

import com.banking.bank_app.entity.RefreshToken;

public interface RefreshTokenService {

    RefreshToken createRefreshToken(String username);
    RefreshToken verifyExpiration(RefreshToken token);
}
