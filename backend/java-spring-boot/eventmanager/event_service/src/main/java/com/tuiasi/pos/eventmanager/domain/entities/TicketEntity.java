package com.tuiasi.pos.eventmanager.domain.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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


}
