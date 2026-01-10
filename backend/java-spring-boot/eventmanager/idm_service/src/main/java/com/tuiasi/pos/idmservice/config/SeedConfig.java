package com.tuiasi.pos.idmservice.config;

import com.tuiasi.pos.idmservice.persistence.domain.entities.UserEntity;
import com.tuiasi.pos.idmservice.persistence.domain.enums.UserRole;
import com.tuiasi.pos.idmservice.persistence.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SeedConfig {

    @Bean
    CommandLineRunner seedServiceUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${idm.service.email}") String email,
            @Value("${idm.service.password}") String password
    ) {
        return args -> {
            UserEntity user = userRepository.findByEmail(email).orElse(null);

            if (user == null) {
                UserEntity serviceUser = UserEntity.builder()
                        .email(email)
                        .password(passwordEncoder.encode(password))
                        .role(UserRole.ADMIN)
                        .build();
                userRepository.save(serviceUser);
                return;
            }

            String current = user.getPassword();
            boolean looksBcrypt = current != null && current.startsWith("$2");
            if (!looksBcrypt) {
                user.setPassword(passwordEncoder.encode(password));
                userRepository.save(user);
            }
        };
    }

}
