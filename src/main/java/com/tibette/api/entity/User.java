package com.tibette.api.entity;

import com.tibette.api.enums.UserRole;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representa um usuário do sistema.
 * Login é feito exclusivamente via Google OAuth2 —
 * sem senha armazenada aqui.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Email vindo do Google — é o identificador principal
    @Column(nullable = false, unique = true)
    private String email;

    // Nome de exibição (vem do perfil Google, pode ser editado)
    @Column(nullable = false)
    private String displayName;

    // URL do avatar do Google
    private String avatarUrl;

    // Sub do Google (ID único do usuário no Google)
    @Column(nullable = false, unique = true)
    private String googleSub;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.READER;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime lastLoginAt;
}
