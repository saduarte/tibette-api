package com.tibette.api.controller;

import com.tibette.api.dto.PromptDTO.*;
import com.tibette.api.entity.User;
import com.tibette.api.service.PromptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prompts")
@RequiredArgsConstructor
public class PromptController {

    private final PromptService promptService;

    // ── Públicos ─────────────────────────────────────────────────────────────

    /**
     * Lista prompts com filtro de status opcional.
     * Ex: /api/prompts?status=OPEN&page=0&size=20
     */
    @GetMapping
    public Page<PromptResponse> listAll(
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return promptService.listAll(status, page, size);
    }

    /** Detalhe de um prompt */
    @GetMapping("/{id}")
    public ResponseEntity<PromptResponse> getOne(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(promptService.getById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Qualquer pessoa pode postar um prompt.
     * Se estiver logada, o nome é preenchido automaticamente.
     */
    @PostMapping
    public ResponseEntity<PromptResponse> create(
        @Valid @RequestBody CreatePromptRequest request,
        @AuthenticationPrincipal User user  // null se não logada
    ) {
        return ResponseEntity.ok(promptService.create(request, user));
    }

    // ── Autoras logadas ───────────────────────────────────────────────────────

    /**
     * Uma autora claima um prompt (avisa que vai escrever).
     * Requer login.
     */
    @PostMapping("/{id}/claim")
    @PreAuthorize("hasAnyAuthority('AUTHOR', 'MODERATOR')")
    public ResponseEntity<PromptResponse> claim(
        @PathVariable Long id,
        @RequestBody ClaimPromptRequest request
    ) {
        try {
            return ResponseEntity.ok(promptService.claim(id, request.authorId()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ── Moderação ────────────────────────────────────────────────────────────

    /**
     * Marca prompt como concluído vinculando a fic publicada.
     */
    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('MODERATOR')")
    public ResponseEntity<PromptResponse> complete(
        @PathVariable Long id,
        @RequestBody CompletePromptRequest request
    ) {
        try {
            return ResponseEntity.ok(promptService.complete(id, request.fanficId()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /** Remove um prompt (só moderadora) */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MODERATOR')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            promptService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
