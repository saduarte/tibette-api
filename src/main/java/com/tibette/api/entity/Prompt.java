package com.tibette.api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representa um prompt/spark postado no Prompt Board.
 * Qualquer pessoa pode postar. Autoras podem "claimar" um prompt.
 */
@Entity
@Table(name = "prompts")
@Getter
@Setter
@NoArgsConstructor
public class Prompt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // Tags de contexto (angst, fluff, AU...)
    @ElementCollection
    @CollectionTable(name = "prompt_tags", joinColumns = @JoinColumn(name = "prompt_id"))
    @Column(name = "tag")
    private java.util.List<String> tags;

    // Quem postou (pode ser anônimo)
    @ManyToOne
    @JoinColumn(name = "posted_by_user_id")
    private User postedBy;

    private String posterName; // para posts anônimos

    // Autora que "claimou" o prompt
    @ManyToOne
    @JoinColumn(name = "claimed_by_author_id")
    private Author claimedBy;

    // Se o prompt foi transformado em fic
    @OneToOne
    @JoinColumn(name = "resulting_fanfic_id")
    private Fanfic resultingFanfic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PromptStatus status = PromptStatus.OPEN;

    @Column(nullable = false, updatable = false)
    private LocalDateTime postedAt = LocalDateTime.now();

    public enum PromptStatus {
        OPEN,       // disponível para qualquer autora
        CLAIMED,    // uma autora está escrevendo
        COMPLETED   // fic publicada!
    }
}
