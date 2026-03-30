package com.tibette.api.entity;

import com.tibette.api.enums.FicStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Representa uma fanfic recomendada no arquivo.
 * O sistema NÃO hospeda o conteúdo — apenas registra metadados
 * e o link para a plataforma original (AO3, FFN, etc).
 */
@Entity
@Table(name = "fanfics")
@Getter
@Setter
@NoArgsConstructor
public class Fanfic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private Author author;

    // Link para a fic na plataforma original
    @Column(nullable = false)
    private String externalUrl;

    // Plataforma onde está publicada (AO3, FFN, Wattpad...)
    private String platform;

    // Sinopse/descrição
    @Column(columnDefinition = "TEXT")
    private String summary;

    // Tags: AU, angst, fluff, smut, etc.
    @ElementCollection
    @CollectionTable(name = "fanfic_tags", joinColumns = @JoinColumn(name = "fanfic_id"))
    @Column(name = "tag")
    private List<String> tags;

    // Avaliação pessoal da moderadora (1-5 estrelas)
    private Integer curatorRating;

    // Nota/review da moderadora
    @Column(columnDefinition = "TEXT")
    private String curatorNote;

    // Status de moderação
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FicStatus status = FicStatus.PENDING;

    // Quem submeteu a recomendação (pode ser anônimo)
    @ManyToOne
    @JoinColumn(name = "submitted_by_user_id")
    private User submittedBy;

    // Para submissões anônimas
    private String submitterName;
    private String submitterEmail;

    // Quem aprovou/rejeitou
    @ManyToOne
    @JoinColumn(name = "moderated_by_user_id")
    private User moderatedBy;

    private String rejectionReason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    private LocalDateTime moderatedAt;

    // Contadores
    private Integer wordCount;
    private Boolean isComplete;
    private String language = "pt";
}
