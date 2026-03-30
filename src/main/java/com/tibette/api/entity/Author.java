package com.tibette.api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Representa uma autora de fanfics.
 * Pode ou não ter uma conta (User) no sistema.
 * Uma autora pode ser cadastrada pela moderadora mesmo sem ter conta.
 */
@Entity
@Table(name = "authors")
@Getter
@Setter
@NoArgsConstructor
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome de caneta da autora (ex: "username no AO3")
    @Column(nullable = false)
    private String penName;

    // Link para o perfil da autora na plataforma original
    private String profileUrl;

    // Bio opcional
    @Column(columnDefinition = "TEXT")
    private String bio;

    // Se a autora criou conta no sistema, vinculamos aqui
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    // Fanfics escritas por ela
    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY)
    private List<Fanfic> fanfics;
}
