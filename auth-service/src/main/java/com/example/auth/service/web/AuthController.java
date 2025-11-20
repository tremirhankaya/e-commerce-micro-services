package com.example.auth.service.web;

import com.example.auth.service.exception.InvalidCredentialsException;
import com.example.auth.service.exception.RoleNotFoundException;
import com.example.auth.service.security.JwtService;
import com.example.auth.service.web.dto.AuthDtos;
import com.example.auth.service.domain.Role;
import com.example.auth.service.domain.User;
import com.example.auth.service.repo.RoleRepository;
import com.example.auth.service.repo.UserRepository;
import com.example.common.logging.dto.LogMessage;
import com.example.common.logging.publisher.LogPublisher;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder pe;
    private final JwtService jwt;

    private final LogPublisher logPublisher;
    @Value("${spring.application.name}")
    private String serviceName;

    @PostMapping("/login")
    public AuthDtos.TokenResponse login(@RequestBody AuthDtos.LoginRequest r) {
        var u = users.findByUsername(r.username())
                .orElseThrow(InvalidCredentialsException::new);

        if (!u.isEnabled() || !pe.matches(r.password(), u.getPassword())) {
            throw new InvalidCredentialsException();
        }

        var rs = u.getRoles().stream().map(Role::getName).toList();

        String logText = "User login successful: " + r.username();
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));
        log.info(logText);

        return new AuthDtos.TokenResponse(
                jwt.accessToken(u.getUsername(), rs),
                jwt.refreshToken(u.getUsername())
        );
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public void register(@RequestBody AuthDtos.RegisterRequest r) {
        var roleEntities = new HashSet<Role>();
        for (String rn : r.roles()) {
            roleEntities.add(roles.findByName(rn)
                    .orElseThrow(() -> new RoleNotFoundException(rn)));
        }
        var u = User.builder()
                .username(r.username())
                .password(pe.encode(r.password()))
                .enabled(true)
                .roles(roleEntities)
                .build();
        users.save(u);

        String logText = "User registration successful: " + r.username();
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));
        log.info(logText);
    }
}