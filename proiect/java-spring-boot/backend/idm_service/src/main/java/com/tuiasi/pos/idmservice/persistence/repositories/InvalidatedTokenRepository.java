package com.tuiasi.pos.idmservice.persistence.repositories;

import com.tuiasi.pos.idmservice.persistence.domain.entities.InvalidatedTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedTokenEntity, String> {
    boolean existsByJti(String jti);
    void deleteByExpiresAtBefore(LocalDateTime dateTime);
}