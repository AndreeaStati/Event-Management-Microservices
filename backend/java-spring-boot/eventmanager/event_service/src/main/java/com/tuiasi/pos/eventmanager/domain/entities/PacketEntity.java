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
@Table(name="packets")
public class PacketEntity {
    @Id
    @Column(name="packet_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer packetId;

    @Column(name = "owner_id")
    private Integer ownerId;

    @Column(name = "name", length = 50, unique = true, nullable = false)
    private String name;

    @Column(name = "location", length = 100)
    private String location;

    @Lob
    @Column(name = "description")
    private String description;

    @Column(name = "seats")
    private Integer seats;

}
