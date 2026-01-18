package com.tuiasi.pos.idmservice.security;

import com.tuiasi.pos.idmservice.persistence.domain.entities.InvalidatedTokenEntity;
import com.tuiasi.pos.idmservice.persistence.repositories.InvalidatedTokenRepository;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Service
@EnableScheduling
public class TokenBlacklistService {

    private final InvalidatedTokenRepository repository;

    @Autowired
    public TokenBlacklistService(InvalidatedTokenRepository repository) {
        this.repository = repository;
    }

    public void blacklistToken(Claims claims) {
        String jti = claims.getId();
        Date expirationDate = claims.getExpiration();

        LocalDateTime expiresAt = Instant.ofEpochMilli(expirationDate.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        InvalidatedTokenEntity token = new InvalidatedTokenEntity();
        token.setJti(jti);
        token.setInvalidatedAt(LocalDateTime.now());
        token.setExpiresAt(expiresAt);

        repository.save(token);
    }


    public boolean isBlacklisted(String jti) {
        return repository.existsByJti(jti);
    }

    @Scheduled(fixedRate = 3600000)
    public void cleanBlacklist() {
        repository.deleteByExpiresAtBefore(LocalDateTime.now());
    }
}