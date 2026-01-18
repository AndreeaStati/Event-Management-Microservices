package com.tuiasi.pos.idmservice.persistence.domain.dtos;

import com.tuiasi.pos.idmservice.persistence.domain.enums.UserRole;

public record UpdateUserRequest(String email, String password, UserRole role) {}
