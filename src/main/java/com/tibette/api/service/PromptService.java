package com.tibette.api.service;

import com.tibette.api.dto.PromptDTO.*;
import com.tibette.api.entity.Author;
import com.tibette.api.entity.Fanfic;
import com.tibette.api.entity.Prompt;
import com.tibette.api.entity.Prompt.PromptStatus;
import com.tibette.api.entity.User;
import com.tibette.api.repository.AuthorRepository;
import com.tibette.api.repository.FanficRepository;
import com.tibette.api.repository.PromptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PromptService {

    private final PromptRepository promptRepository;
    private final AuthorRepository authorRepository;
    private final FanficRepository fanficRepository;

    public Page<PromptResponse> listAll(String statusFilter, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("postedAt").descending());

        Page<Prompt> prompts;
        if (statusFilter != null && !statusFilter.isBlank()) {
            try {
                PromptStatus status = PromptStatus.valueOf(statusFilter.toUpperCase());
                prompts = promptRepository.findByStatus(status, pageable);
            } catch (IllegalArgumentException e) {
                prompts = promptRepository.findAllByOrderByPostedAtDesc(pageable);
            }
        } else {
            prompts = promptRepository.findAllByOrderByPostedAtDesc(pageable);
        }

        return prompts.map(this::toResponse);
    }

    public PromptResponse getById(Long id) {
        Prompt prompt = promptRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Prompt não encontrado: " + id));
        return toResponse(prompt);
    }

    public PromptResponse create(CreatePromptRequest request, User user) {
        Prompt prompt = new Prompt();
        prompt.setContent(request.content());
        prompt.setTags(request.tags());
        prompt.setStatus(PromptStatus.OPEN);

        if (user != null) {
            prompt.setPostedBy(user);
            prompt.setPosterName(user.getDisplayName());
        } else {
            prompt.setPosterName(
                request.posterName() != null ? request.posterName() : "Anônima"
            );
        }

        return toResponse(promptRepository.save(prompt));
    }

    /**
     * Uma autora "claima" um prompt — avisa que vai escrever essa história.
     */
    public PromptResponse claim(Long promptId, Long authorId) {
        Prompt prompt = promptRepository.findById(promptId)
            .orElseThrow(() -> new RuntimeException("Prompt não encontrado: " + promptId));

        if (prompt.getStatus() != PromptStatus.OPEN) {
            throw new RuntimeException("Este prompt não está disponível para claim.");
        }

        Author author = authorRepository.findById(authorId)
            .orElseThrow(() -> new RuntimeException("Autora não encontrada: " + authorId));

        prompt.setClaimedBy(author);
        prompt.setStatus(PromptStatus.CLAIMED);

        return toResponse(promptRepository.save(prompt));
    }

    /**
     * Marca o prompt como concluído vinculando a fic que foi escrita.
     * Só moderadora ou a própria autora que claimou pode fazer isso.
     */
    public PromptResponse complete(Long promptId, Long fanficId) {
        Prompt prompt = promptRepository.findById(promptId)
            .orElseThrow(() -> new RuntimeException("Prompt não encontrado: " + promptId));

        Fanfic fanfic = fanficRepository.findById(fanficId)
            .orElseThrow(() -> new RuntimeException("Fic não encontrada: " + fanficId));

        prompt.setResultingFanfic(fanfic);
        prompt.setStatus(PromptStatus.COMPLETED);

        return toResponse(promptRepository.save(prompt));
    }

    public void delete(Long id) {
        if (!promptRepository.existsById(id)) {
            throw new RuntimeException("Prompt não encontrado: " + id);
        }
        promptRepository.deleteById(id);
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private PromptResponse toResponse(Prompt p) {
        return new PromptResponse(
            p.getId(),
            p.getContent(),
            p.getTags(),
            p.getPosterName(),
            p.getStatus(),
            p.getClaimedBy() != null ? p.getClaimedBy().getPenName() : null,
            p.getResultingFanfic() != null ? p.getResultingFanfic().getId() : null,
            p.getPostedAt()
        );
    }
}
