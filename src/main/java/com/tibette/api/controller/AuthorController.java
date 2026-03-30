package com.tibette.api.controller;

import com.tibette.api.dto.AuthorDTO.*;
import com.tibette.api.service.AuthorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    // ── Públicos ─────────────────────────────────────────────────────────────

    /** Lista todas as autoras com contagem de fics */
    @GetMapping
    public List<AuthorResponse> listAll() {
        return authorService.listAll();
    }

    /** Perfil de uma autora específica */
    @GetMapping("/{id}")
    public ResponseEntity<AuthorResponse> getOne(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(authorService.getById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ── Moderação ────────────────────────────────────────────────────────────

    /** Cadastra uma nova autora manualmente (moderadora) */
    @PostMapping
    @PreAuthorize("hasAuthority('MODERATOR')")
    public ResponseEntity<AuthorResponse> create(@Valid @RequestBody CreateAuthorRequest request) {
        try {
            return ResponseEntity.ok(authorService.create(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /** Atualiza dados de uma autora (moderadora) */
    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('MODERATOR')")
    public ResponseEntity<AuthorResponse> update(
        @PathVariable Long id,
        @RequestBody UpdateAuthorRequest request
    ) {
        try {
            return ResponseEntity.ok(authorService.update(id, request));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /** Remove uma autora (moderadora) */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MODERATOR')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            authorService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
