package com.tuiasi.pos.clientservice.domain.entities;

import org.springframework.data.annotation.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Document (collection = "clients")
public class ClientEntity {

    @Id
    private ObjectId id;

    private String email;

    private String lastName;
    private boolean isLastNamePublic = true;

    private String firstName;
    private boolean isFirstNamePublic = true;

    private Map<String, String> socialLinks = new HashMap<>(); // platforma - link
    private Map<String, Boolean> socialLinksPublic = new HashMap<>(); // pt fiecare platforma flag

    private List<TicketInfoEntity> tickets = new ArrayList<>();
}
