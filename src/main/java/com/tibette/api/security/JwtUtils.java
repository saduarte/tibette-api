package com.tibette.api.security;

import com.tibette.api.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Responsável por gerar, validar e extrair dados de tokens JWT.
 */
@Component
public class JwtUtils {

    @Value("${app.jwt-secret}")
    private String jwtSecret;

    @Value("${app.jwt-expiration-ms}")
    private long jwtExpirationMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Gera um JWT contendo os dados do usuário logado.
     */
    public String generateToken(User user) {
        return Jwts.builder()
            .subject(user.getGoogleSub())
            .claim("id", user.getId())
            .claim("email", user.getEmail())
            .claim("displayName", user.getDisplayName())
            .claim("role", user.getRole().name())
            .claim("avatarUrl", user.getAvatarUrl())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
            .signWith(getSigningKey())
            .compact();
    }

    /**
     * Valida o token e retorna true se for válido.
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            // Token expirado — usuário precisa logar de novo
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            // Token inválido ou malformado
            return false;
        }
    }

    /**
     * Extrai o googleSub (subject) do token.
     */
    public String getGoogleSubFromToken(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * Extrai o papel (role) do token — evita ir ao banco a cada request.
     */
    public String getRoleFromToken(String token) {
        return getClaims(token).get("role", String.class);
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}
