package com.mangaflow.auth.service;

import com.mangaflow.auth.model.Credencial;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    @Value("${jwt.secret:MangaFlowSuperSecretKeyParaJWT2026DuocUCFullStack2!}")
    private String jwtSecret;

    @Value("${jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generarToken(Credencial credencial) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(credencial.getCorreo())
                .claim("personaId", credencial.getPersonaId())
                .claim("rol", credencial.getRol().name())
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(getSigningKey())
                .compact();
    }

    public Map<String, Object> validarYExtraerClaims(String token) {
        String limpio = token.startsWith("Bearer ") ? token.substring(7).trim() : token.trim();
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(limpio)
                .getPayload();

        return Map.of(
                "valido", true,
                "correo", claims.getSubject(),
                "personaId", claims.get("personaId"),
                "rol", claims.get("rol"),
                "expiracion", claims.getExpiration()
        );
    }
}