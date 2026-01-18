package com.tuiasi.pos.eventmanager.repositories;

import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PacketRepository extends JpaRepository<PacketEntity, Integer> {
    boolean existsByName(String name);
}
