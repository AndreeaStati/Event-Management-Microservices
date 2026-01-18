package com.tuiasi.pos.idmservice.config;

import com.tuiasi.pos.idmservice.persistence.domain.entities.UserEntity;
import com.tuiasi.pos.idmservice.persistence.domain.enums.UserRole;
import com.tuiasi.pos.idmservice.persistence.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;

@Configuration
public class SeedUsersConfig {

    @Bean
    CommandLineRunner seedUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${idm.seed.users:}") String seedUsers
    ) {
        return args -> {
            if (seedUsers == null || seedUsers.trim().isEmpty()) {
                return;
            }

            Arrays.stream(seedUsers.split("\\s*,\\s*"))
                    .filter(s -> !s.isBlank())
                    .forEach(entry -> upsertUser(entry, userRepository, passwordEncoder));
        };
    }

    private void upsertUser(String entry,
                            UserRepository userRepository,
                            PasswordEncoder passwordEncoder) {
        // format: email:password:ROLE
        String[] parts = entry.split(":", 3);
        if (parts.length != 3) {
            return;
        }

        String email = parts[0].trim();
        String rawPassword = parts[1];
        String roleStr = parts[2].trim();

        UserRole role;
        try {
            role = UserRole.valueOf(roleStr);
        } catch (IllegalArgumentException ex) {
            return; // rol invalid
        }

        UserEntity user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            UserEntity newUser = UserEntity.builder()
                    .email(email)
                    .password(passwordEncoder.encode(rawPassword))
                    .role(role)
                    .build();
            userRepository.save(newUser);
            return;
        }

        // update doar daca parola nu e bcrypt (ca in SeedConfig-ul tau)
        String current = user.getPassword();
        boolean looksBcrypt = current != null && current.startsWith("$2");

        boolean roleDiffers = user.getRole() != role;

        if (!looksBcrypt) {
            user.setPassword(passwordEncoder.encode(rawPassword));
        }
        if (roleDiffers) {
            user.setRole(role);
        }

        if (!looksBcrypt || roleDiffers) {
            userRepository.save(user);
        }
    }
}
