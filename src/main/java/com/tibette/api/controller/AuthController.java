package com.tibette.api.controller;

import com.tibette.api.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * O fluxo de login (OAuth2 + geração do JWT) está no OAuth2SuccessHandler.
 * Este controller cuida apenas de consultas sobre o usuário logado.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    /**
     * Retorna os dados do usuário autenticado pelo JWT.
     * O front chama este endpoint para saber quem está logado
     * e qual é o papel dele (MODERATOR, AUTHOR, READER).
     */
    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal User user) {
        if (user == null) {
            return Map.of("authenticated", false);
        }

        return Map.of(
            "authenticated", true,
            "id",          user.getId(),
            "email",       user.getEmail(),
            "displayName", user.getDisplayName(),
            "role",        user.getRole(),
            "avatarUrl",   user.getAvatarUrl() != null ? user.getAvatarUrl() : ""
        );
    }
}
