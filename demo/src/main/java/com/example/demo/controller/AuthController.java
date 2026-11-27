
package com.example.demo.controller;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.example.demo.dto.AuthResponseDTO;
import com.example.demo.dto.LoginRequestDTO;
import com.example.demo.dto.RegisterRequestDTO;
import com.example.demo.dto.UserResponseDTO;
import com.example.demo.model.AppUser;
import com.example.demo.repo.appUserRepo;
import com.example.demo.service.JwtTokenService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final appUserRepo userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    public AuthController(
            appUserRepo userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequestDTO request) {

        if (userRepository.existsByUsername(request.username())) {
            return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body("El nombre de usuario ya está registrado");
        }

        AppUser user = AppUser.builder()
            .username(request.username())
            .password(passwordEncoder.encode(request.password()))
            .roles(Set.of("USER"))
            .build();

        AppUser savedUser = userRepository.save(user);

        UserResponseDTO response = new UserResponseDTO(
            savedUser.getId(),
            savedUser.getUsername(),
            savedUser.getRoles()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequestDTO request) {

        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.username(),
                    request.password()
                )
            );

            AppUser user = userRepository
                .findByUsername(request.username())
                .orElseThrow();

            String token = jwtTokenService.generateToken(user);

            AuthResponseDTO response = new AuthResponseDTO(
                token,
                "Bearer"
            );

            return ResponseEntity.ok(response);

        } catch (AuthenticationException exception) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Usuario o contraseña incorrectos");
        }
    }
}
