package com.tuiasi.pos.eventmanager.repositories;

import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface EventRepository extends JpaRepository<EventEntity, Integer> {

    boolean existsByName(String name);

    @Query("SELECT e from EventEntity e where e.location = ?1")
    Iterable<EventEntity> findEventsWithSpecifiedLocation(String location);

    @Query("SELECT e FROM EventEntity e WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', ?1, '%'))")
    List<EventEntity> findEventsByNameContaining(String name);


}
