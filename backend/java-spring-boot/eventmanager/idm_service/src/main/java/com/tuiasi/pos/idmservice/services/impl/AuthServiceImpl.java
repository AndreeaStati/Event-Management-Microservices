package com.tuiasi.pos.idmservice.services.impl;

import com.tuiasi.pos.idmservice.persistence.domain.dtos.LoginRequestDto;
import com.tuiasi.pos.idmservice.persistence.domain.dtos.TokenResponseDto;
import com.tuiasi.pos.idmservice.persistence.domain.dtos.ValidationResponseDto;
import com.tuiasi.pos.idmservice.persistence.domain.entities.UserEntity;
import com.tuiasi.pos.idmservice.persistence.repositories.UserRepository;
import com.tuiasi.pos.idmservice.security.JwtService;
import com.tuiasi.pos.idmservice.security.TokenBlacklistService;
import com.tuiasi.pos.idmservice.services.AuthService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenBlacklistService blacklistService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           TokenBlacklistService blacklistService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.blacklistService = blacklistService;
    }

    @Override
    public TokenResponseDto login(LoginRequestDto request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            return new TokenResponseDto(null, false, "Missing credentials");
        }

        UserEntity user = userRepository.findByEmail(request.getEmail()).orElse(null);
        if (user == null) {
            return new TokenResponseDto(null, false, "Invalid email or password");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return new TokenResponseDto(null, false, "Invalid email or password");
        }

        String token = jwtService.generateToken(user);
        return new TokenResponseDto(token, true, "OK");
    }

    @Override
    public ValidationResponseDto validateToken(String token) {
        if (token == null || token.isBlank()) {
            return new ValidationResponseDto(false, false, null, null, "Missing token");
        }

        try {
            Claims claims = jwtService.parseToken(token);

            String jti = claims.getId();
            if (blacklistService.isBlacklisted(jti)) {
                return new ValidationResponseDto(false, false, null, null, "Token blacklisted");
            }

            Long userId = Long.valueOf(claims.getSubject());
            String role = claims.get("role", String.class);

            return new ValidationResponseDto(true, false, userId, role, "VALID");

        } catch (ExpiredJwtException ex) {
            Claims claims = ex.getClaims();
            if (claims != null) {
                blacklistService.blacklistToken(claims);
            }
            return new ValidationResponseDto(false, true, null, null, "EXPIRED");

        } catch (JwtException ex) {
            return new ValidationResponseDto(false, false, null, null, "INVALID");
        }
    }

    @Override
    public void logout(String token) {
        if (token == null || token.isBlank()) return;

        try {
            Claims claims = jwtService.parseToken(token);
            blacklistService.blacklistToken(claims);
        } catch (ExpiredJwtException ex) {
            if (ex.getClaims() != null) {
                blacklistService.blacklistToken(ex.getClaims());
            }
        } catch (JwtException ignored) {
        }
    }
}
