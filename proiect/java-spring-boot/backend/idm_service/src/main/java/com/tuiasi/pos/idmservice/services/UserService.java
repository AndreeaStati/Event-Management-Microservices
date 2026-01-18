package com.tuiasi.pos.idmservice.services;

import com.tuiasi.pos.idmservice.persistence.domain.dtos.CreateUserRequest;
import com.tuiasi.pos.idmservice.persistence.domain.dtos.UpdateUserRequest;
import com.tuiasi.pos.idmservice.persistence.domain.dtos.UserDto;

import java.util.List;

public interface UserService {
    List<UserDto> findAll();
    UserDto create(CreateUserRequest req);
    UserDto update(Long id, UpdateUserRequest req);
    void delete(Long id);
}
