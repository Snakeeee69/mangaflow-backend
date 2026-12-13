package com.mangaflow.auth.controller;

import com.mangaflow.auth.dto.AuthResponse;
import com.mangaflow.auth.dto.LoginRequest;
import com.mangaflow.auth.dto.LoginResponse;
import com.mangaflow.auth.dto.RegistroAuthRequest;
import com.mangaflow.auth.service.AuthService;
import com.mangaflow.auth.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/mangas/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/registrar")
    @Operation(summary = "Registrar credencial de usuario")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroAuthRequest request) {
        AuthResponse response = authService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener token JWT")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/validar")
    @Operation(summary = "Validar token JWT y obtener claims")
    public ResponseEntity<?> validarToken(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("valido", false, "error", "Falta cabecera Authorization Bearer"));
        }
        try {
            return ResponseEntity.ok(jwtService.validarYExtraerClaims(authorizationHeader));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("valido", false, "error", "Token JWT inválido o expirado"));
        }
    }

    @GetMapping
    public ResponseEntity<?> listarCredenciales() {
        return ResponseEntity.ok(authService.listarCredenciales());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuthResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(authService.buscarPorId(id));
    }

    @GetMapping("/persona/{personaId}")
    public ResponseEntity<AuthResponse> buscarPorPersona(@PathVariable Long personaId) {
        return ResponseEntity.ok(authService.buscarPorPersona(personaId));
    }

    @GetMapping("/{id}/existe")
    public ResponseEntity<Boolean> existeCredencial(@PathVariable Long id) {
        return ResponseEntity.ok(authService.existeCredencial(id));
    }

    @PutMapping("/{id}/desactivar")
    public ResponseEntity<AuthResponse> desactivarCredencial(@PathVariable Long id) {
        return ResponseEntity.ok(authService.desactivarCredencial(id));
    }
}