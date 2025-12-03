package com.tuiasi.pos.eventmanager.domain.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name="tickets")
public class TicketEntity {
    @Id
    @Column(name="code")
    private String ticketCode;

    @ManyToOne
    @JoinColumn(name="packet_id")
    private PacketEntity packetId;

    @ManyToOne
    @JoinColumn (name="event_id")
    private EventEntity eventId;


    // Metoda apelata automat de JPA inainte de inserare
    @PrePersist
    public void prePersist() {
        if (this.ticketCode == null || this.ticketCode.isEmpty()) {
            this.ticketCode = generateCode();
        }
    }

    private String generateCode() {
        // Genereaza un cod scurt de tipul "B-ABC123"
        return "B-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

}
