package com.tuiasi.pos.clientservice.repositories;

import com.tuiasi.pos.clientservice.domain.entities.ClientEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ClientRepository extends MongoRepository<ClientEntity, String> {
}
