package com.tuiasi.pos.idmservice.controllers;

import com.tuiasi.pos.idmservice.persistence.domain.dtos.UserDto;
import com.tuiasi.pos.idmservice.persistence.repositories.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUsersController {

    private final UserRepository userRepository;

    public AdminUsersController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<UserDto> getAll() {
        return userRepository.findAll().stream()
                .map(u -> new UserDto(u.getId(), u.getEmail(), u.getRole()))
                .toList();
    }
}
