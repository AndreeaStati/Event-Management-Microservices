package com.tuiasi.pos.idmservice.services;

import com.tuiasi.pos.idmservice.persistence.domain.dtos.LoginRequestDto;
import com.tuiasi.pos.idmservice.persistence.domain.dtos.TokenResponseDto;
import com.tuiasi.pos.idmservice.persistence.domain.dtos.ValidationResponseDto;

public interface AuthService {
    TokenResponseDto login(LoginRequestDto request);
    ValidationResponseDto validateToken(String token);
    void logout(String token);
}
