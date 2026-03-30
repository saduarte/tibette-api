package com.tibette.api.service;

import com.tibette.api.dto.AuthorDTO.*;
import com.tibette.api.entity.Author;
import com.tibette.api.enums.FicStatus;
import com.tibette.api.repository.AuthorRepository;
import com.tibette.api.repository.FanficRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final FanficRepository fanficRepository;

    public List<AuthorResponse> listAll() {
        return authorRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public AuthorResponse getById(Long id) {
        Author author = authorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Autora não encontrada: " + id));
        return toResponse(author);
    }

    public AuthorResponse create(CreateAuthorRequest request) {
        // Verifica se já existe autora com esse nome de caneta
        authorRepository.findByPenNameIgnoreCase(request.penName()).ifPresent(a -> {
            throw new RuntimeException("Já existe uma autora com esse nome: " + request.penName());
        });

        Author author = new Author();
        author.setPenName(request.penName());
        author.setProfileUrl(request.profileUrl());
        author.setBio(request.bio());

        return toResponse(authorRepository.save(author));
    }

    public AuthorResponse update(Long id, UpdateAuthorRequest request) {
        Author author = authorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Autora não encontrada: " + id));

        if (request.penName() != null && !request.penName().isBlank()) {
            author.setPenName(request.penName());
        }
        if (request.profileUrl() != null) {
            author.setProfileUrl(request.profileUrl());
        }
        if (request.bio() != null) {
            author.setBio(request.bio());
        }

        return toResponse(authorRepository.save(author));
    }

    public void delete(Long id) {
        if (!authorRepository.existsById(id)) {
            throw new RuntimeException("Autora não encontrada: " + id);
        }
        authorRepository.deleteById(id);
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private AuthorResponse toResponse(Author author) {
        // Conta fics aprovadas dessa autora
        int ficCount = fanficRepository
            .findByAuthorIdAndStatus(author.getId(), FicStatus.APPROVED,
                org.springframework.data.domain.PageRequest.of(0, 1))
            .getTotalElements() > 0
            ? (int) fanficRepository
                .findByAuthorIdAndStatus(author.getId(), FicStatus.APPROVED,
                    org.springframework.data.domain.PageRequest.of(0, Integer.MAX_VALUE))
                .getTotalElements()
            : 0;

        return new AuthorResponse(
            author.getId(),
            author.getPenName(),
            author.getProfileUrl(),
            author.getBio(),
            author.getUser() != null ? author.getUser().getId() : null,
            ficCount
        );
    }
}
