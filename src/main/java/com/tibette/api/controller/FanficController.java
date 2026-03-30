package com.tibette.api.controller;

import com.tibette.api.dto.FanficDTO.*;
import com.tibette.api.entity.Author;
import com.tibette.api.entity.Fanfic;
import com.tibette.api.entity.User;
import com.tibette.api.enums.FicStatus;
import com.tibette.api.repository.AuthorRepository;
import com.tibette.api.repository.FanficRepository;
import com.tibette.api.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/fanfics")
@RequiredArgsConstructor
public class FanficController {

    private final FanficRepository fanficRepository;
    private final AuthorRepository authorRepository;
    private final UserRepository userRepository;

    // ═══════════════════════════════════════════
    // ROTAS PÚBLICAS
    // ═══════════════════════════════════════════

    /** Lista fanfics aprovadas com paginação e busca */
    @GetMapping
    public Page<FanficResponse> listApproved(
        @RequestParam(required = false) String query,
        @RequestParam(required = false) String tag,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("moderatedAt").descending());

        Page<Fanfic> fanfics;
        if (query != null && !query.isBlank()) {
            fanfics = fanficRepository.searchApproved(query, pageable);
        } else if (tag != null && !tag.isBlank()) {
            fanfics = fanficRepository.findByTag(tag, pageable);
        } else {
            fanfics = fanficRepository.findByStatus(FicStatus.APPROVED, pageable);
        }

        return fanfics.map(this::toPublicResponse);
    }

    /** Detalhe de uma fanfic específica */
    @GetMapping("/{id}")
    public ResponseEntity<FanficResponse> getOne(@PathVariable Long id) {
        return fanficRepository.findById(id)
            .filter(f -> f.getStatus() == FicStatus.APPROVED)
            .map(f -> ResponseEntity.ok(toPublicResponse(f)))
            .orElse(ResponseEntity.notFound().build());
    }

    /** Submissão pública — qualquer pessoa pode recomendar uma fic */
    @PostMapping("/submit")
    public ResponseEntity<String> submit(
        @Valid @RequestBody SubmitFanficRequest request,
        @AuthenticationPrincipal OAuth2User oauthUser
    ) {
        // Busca ou cria a autora
        Author author = authorRepository.findByPenNameIgnoreCase(request.authorPenName())
            .orElseGet(() -> {
                Author newAuthor = new Author();
                newAuthor.setPenName(request.authorPenName());
                newAuthor.setProfileUrl(request.authorProfileUrl());
                return authorRepository.save(newAuthor);
            });

        Fanfic fanfic = new Fanfic();
        fanfic.setTitle(request.title());
        fanfic.setAuthor(author);
        fanfic.setExternalUrl(request.externalUrl());
        fanfic.setPlatform(request.platform());
        fanfic.setSummary(request.summary());
        fanfic.setTags(request.tags());
        fanfic.setWordCount(request.wordCount());
        fanfic.setIsComplete(request.isComplete());
        fanfic.setLanguage(request.language() != null ? request.language() : "pt");
        fanfic.setStatus(FicStatus.PENDING);
        fanfic.setSubmitterName(request.submitterName());
        fanfic.setSubmitterEmail(request.submitterEmail());

        // Se o submissor estiver logado, vincula
        if (oauthUser != null) {
            String sub = oauthUser.getAttribute("sub");
            userRepository.findByGoogleSub(sub).ifPresent(fanfic::setSubmittedBy);
        }

        fanficRepository.save(fanfic);
        return ResponseEntity.ok("Fic submetida com sucesso! Aguardando moderação 🌹");
    }

    // ═══════════════════════════════════════════
    // ROTAS DE MODERAÇÃO (só MODERATOR acessa)
    // ═══════════════════════════════════════════

    /** Fila de fics pendentes */
    @GetMapping("/moderation/pending")
    @PreAuthorize("hasAuthority('MODERATOR')")
    public List<ModerationFanficResponse> getPending() {
        return fanficRepository
            .findByStatusOrderBySubmittedAtAsc(FicStatus.PENDING)
            .stream()
            .map(this::toModerationResponse)
            .toList();
    }

    /** Aprovar ou rejeitar uma fic */
    @PatchMapping("/moderation/{id}")
    @PreAuthorize("hasAuthority('MODERATOR')")
    public ResponseEntity<String> moderate(
        @PathVariable Long id,
        @RequestBody ModerationActionRequest request,
        @AuthenticationPrincipal OAuth2User oauthUser
    ) {
        Fanfic fanfic = fanficRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Fic não encontrada"));

        fanfic.setStatus(request.newStatus());
        fanfic.setModeratedAt(LocalDateTime.now());

        if (request.newStatus() == FicStatus.APPROVED) {
            fanfic.setCuratorRating(request.curatorRating());
            fanfic.setCuratorNote(request.curatorNote());
        } else if (request.newStatus() == FicStatus.REJECTED) {
            fanfic.setRejectionReason(request.rejectionReason());
        }

        // Vincula a moderadora
        String sub = oauthUser.getAttribute("sub");
        userRepository.findByGoogleSub(sub).ifPresent(fanfic::setModeratedBy);

        fanficRepository.save(fanfic);

        String msg = request.newStatus() == FicStatus.APPROVED
            ? "Fic aprovada com sucesso! ✨"
            : "Fic rejeitada.";
        return ResponseEntity.ok(msg);
    }

    // ═══════════════════════════════════════════
    // HELPERS
    // ═══════════════════════════════════════════

    private FanficResponse toPublicResponse(Fanfic f) {
        return new FanficResponse(
            f.getId(),
            f.getTitle(),
            f.getAuthor() != null ? f.getAuthor().getPenName() : null,
            f.getExternalUrl(),
            f.getPlatform(),
            f.getSummary(),
            f.getTags(),
            f.getWordCount(),
            f.getIsComplete(),
            f.getLanguage(),
            f.getCuratorRating(),
            f.getCuratorNote(),
            f.getStatus(),
            f.getSubmittedAt(),
            f.getModeratedAt()
        );
    }

    private ModerationFanficResponse toModerationResponse(Fanfic f) {
        return new ModerationFanficResponse(
            f.getId(),
            f.getTitle(),
            f.getAuthor() != null ? f.getAuthor().getPenName() : null,
            f.getExternalUrl(),
            f.getPlatform(),
            f.getSummary(),
            f.getTags(),
            f.getStatus(),
            f.getSubmitterName(),
            f.getSubmitterEmail(),
            f.getSubmittedAt(),
            f.getRejectionReason()
        );
    }
}
