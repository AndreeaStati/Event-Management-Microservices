package com.tuiasi.pos.idmservice.security;

import com.tuiasi.pos.idmservice.persistence.domain.entities.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.function.Function;

@Component
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateToken(UserEntity user) {
        return Jwts.builder()
                .claim("role", user.getRole().name())
                .claim("email", user.getEmail())
                .setSubject(String.valueOf(user.getId()))
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(Instant.now().plusMillis(expiration)))
                .setIssuer("idm-service")
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = parseToken(token);
        return claimsResolver.apply(claims);
    }

    public String extractEmail(String token) {
        return extractClaim(token, claims -> claims.get("email", String.class));
    }

    public Long extractUserId(String token) {
        return Long.valueOf(extractClaim(token, Claims::getSubject));
    }


    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    public String extractJti(String token) {
        return extractClaim(token, Claims::getId);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
}


/*

package com.tuiasi.pos.idmservice.services;

import com.tuiasi.pos.idmservice.persistence.domain.dtos.ValidationResponseDto;
import com.tuiasi.pos.idmservice.persistence.domain.entities.UserEntity;

public interface JwtService {
    String generateToken(UserEntity user);
    ValidationResponseDto validateToken(String token);
    void invalidateToken(String token); // pentru Logout
}

package com.tuiasi.pos.idmservice.services.impl;

import com.tuiasi.pos.idmservice.persistence.domain.dtos.ValidationResponseDto;
import com.tuiasi.pos.idmservice.persistence.domain.entities.UserEntity;
import com.tuiasi.pos.idmservice.security.JwtService;
import com.tuiasi.pos.idmservice.security.TokenBlacklistService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class JwtServiceImpl implements com.tuiasi.pos.idmservice.services.JwtService {

    private final JwtService jwtUtil;
    private final TokenBlacklistService tokenBlacklist;

    @Autowired
    public JwtServiceImpl(JwtService jwtUtil, TokenBlacklistService tokenBlacklist) {
        this.jwtUtil = jwtUtil;
        this.tokenBlacklist = tokenBlacklist;
    }

    @Override
    public String generateToken(UserEntity user) {
        return jwtUtil.generateToken(user);
    }

    @Override
    public ValidationResponseDto validateToken(String token) {
        try {
            String jti = jwtUtil.extractJti(token);

            if (tokenBlacklist.isBlacklisted(jti)) {
                return new ValidationResponseDto(false, null, null, "Token has been blacklisted.");
            }

            Claims claims = jwtUtil.parseToken(token);

            if (claims.getExpiration().before(new Date())) {
                tokenBlacklist.blacklistToken(claims, token);
                return new ValidationResponseDto(false, null, null, "Token expired.");
            }

            Long userId = claims.get("userId", Long.class);
            String role = claims.get("role", String.class);

            return new ValidationResponseDto(true, userId, role, "Token is valid.");

        } catch (JwtException e) {
            return new ValidationResponseDto(false, null, null, "Token validation failed: " + e.getMessage());
        } catch (Exception e) {
            return new ValidationResponseDto(false, null, null, "Internal validation error.");
        }
    }

    @Override
    public void invalidateToken(String token) {
        try {
            Claims claims = jwtUtil.parseToken(token);
            tokenBlacklist.blacklistToken(claims, token);
        } catch (JwtException e) {

        }
    }
}
 */