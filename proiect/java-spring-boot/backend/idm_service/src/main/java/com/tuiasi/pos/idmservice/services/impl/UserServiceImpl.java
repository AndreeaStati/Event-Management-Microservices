package com.tuiasi.pos.idmservice.services.impl;

import com.tuiasi.pos.idmservice.persistence.domain.dtos.CreateUserRequest;
import com.tuiasi.pos.idmservice.persistence.domain.dtos.UpdateUserRequest;
import com.tuiasi.pos.idmservice.persistence.domain.dtos.UserDto;
import com.tuiasi.pos.idmservice.persistence.domain.entities.UserEntity;
import com.tuiasi.pos.idmservice.persistence.repositories.UserRepository;
import com.tuiasi.pos.idmservice.services.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public UserServiceImpl(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    private static UserDto toDto(UserEntity u) {
        return new UserDto(u.getId(), u.getEmail(), u.getRole());
    }

    @Override
    public List<UserDto> findAll() {
        return repo.findAll().stream().map(UserServiceImpl::toDto).toList();
    }

    @Override
    public UserDto create(CreateUserRequest req) {
        if (req.email() == null || req.email().isBlank()) throw new IllegalArgumentException("Email required");
        if (req.password() == null || req.password().isBlank()) throw new IllegalArgumentException("Password required");
        if (req.role() == null) throw new IllegalArgumentException("Role required");

        String email = req.email().trim().toLowerCase();
        if (repo.existsByEmail(email)) throw new IllegalStateException("Email already exists");

        UserEntity u = UserEntity.builder()
                .email(email)
                .password(encoder.encode(req.password()))
                .role(req.role())
                .build();

        return toDto(repo.save(u));
    }

    @Override
    public UserDto update(Long id, UpdateUserRequest req) {
        UserEntity u = repo.findById(id).orElseThrow(() -> new IllegalStateException("User not found"));

        if (req.email() != null && !req.email().isBlank()) {
            String email = req.email().trim().toLowerCase();
            if (!email.equalsIgnoreCase(u.getEmail()) && repo.existsByEmail(email)) {
                throw new IllegalStateException("Email already exists");
            }
            u.setEmail(email);
        }

        if (req.role() != null) {
            u.setRole(req.role());
        }

        if (req.password() != null && !req.password().isBlank()) {
            u.setPassword(encoder.encode(req.password()));
        }

        return toDto(repo.save(u));
    }

    @Override
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new IllegalStateException("User not found");
        repo.deleteById(id);
    }
}
