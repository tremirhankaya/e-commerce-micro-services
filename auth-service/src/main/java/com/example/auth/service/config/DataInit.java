package com.example.auth.service.config;

import com.example.auth.service.domain.Role;
import com.example.auth.service.domain.User;
import com.example.auth.service.repo.RoleRepository;
import com.example.auth.service.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInit implements CommandLineRunner {

    private final RoleRepository roles;
    private final UserRepository users;
    private final PasswordEncoder pe;

    @Override
    public void run(String... args) {
        var adminRole = roles.findByName("ADMIN")
                .orElseGet(() -> roles.save(Role.builder().name("ADMIN").build()));
        var userRole = roles.findByName("USER")
                .orElseGet(() -> roles.save(Role.builder().name("USER").build()));

        users.findByUsername("admin").orElseGet(() ->
                users.save(User.builder()
                        .username("admin")
                        .password(pe.encode("admin123"))
                        .enabled(true)
                        .roles(Set.of(adminRole, userRole))
                        .build())
        );

        users.findByUsername("user").orElseGet(() ->
                users.save(User.builder()
                        .username("user")
                        .password(pe.encode("user123"))
                        .enabled(true)
                        .roles(Set.of(userRole))
                        .build())
        );
    }
}
