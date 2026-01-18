package com.tuiasi.pos.idmservice.persistence.domain.dtos;

import com.tuiasi.pos.idmservice.persistence.domain.enums.UserRole;

public record UserDto(Long id, String email, UserRole role) {}
