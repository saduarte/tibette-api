package com.tibette.api.dto;

import com.tibette.api.enums.FicStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public class FanficDTO {

    // DTO para submissão pública de uma fanfic
    public record SubmitFanficRequest(
        @NotBlank(message = "Título é obrigatório")
        String title,

        @NotBlank(message = "URL da fic é obrigatória")
        String externalUrl,

        String platform,

        @NotBlank(message = "Nome da autora é obrigatório")
        String authorPenName,

        String authorProfileUrl,

        @Size(max = 2000, message = "Sinopse deve ter no máximo 2000 caracteres")
        String summary,

        List<String> tags,

        Integer wordCount,
        Boolean isComplete,
        String language,

        // Dados do submissor anônimo (opcionais)
        String submitterName,
        String submitterEmail
    ) {}

    // DTO para resposta pública (sem dados sensíveis)
    public record FanficResponse(
        Long id,
        String title,
        String authorPenName,
        String externalUrl,
        String platform,
        String summary,
        List<String> tags,
        Integer wordCount,
        Boolean isComplete,
        String language,
        Integer curatorRating,
        String curatorNote,
        FicStatus status,
        LocalDateTime submittedAt,
        LocalDateTime moderatedAt
    ) {}

    // DTO para moderação (com mais detalhes)
    public record ModerationFanficResponse(
        Long id,
        String title,
        String authorPenName,
        String externalUrl,
        String platform,
        String summary,
        List<String> tags,
        FicStatus status,
        String submitterName,
        String submitterEmail,
        LocalDateTime submittedAt,
        String rejectionReason
    ) {}

    // DTO para ação de moderação (aprovar/rejeitar)
    public record ModerationActionRequest(
        FicStatus newStatus,
        Integer curatorRating,    // só quando aprovando
        String curatorNote,       // só quando aprovando
        String rejectionReason    // só quando rejeitando
    ) {}
}
