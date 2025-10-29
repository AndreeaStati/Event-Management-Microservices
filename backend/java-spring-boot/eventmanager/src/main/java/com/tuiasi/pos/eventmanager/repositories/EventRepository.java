package com.tuiasi.pos.eventmanager.repositories;

import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface EventRepository extends JpaRepository<EventEntity, Integer> {

    boolean existsByName(String name);

}
