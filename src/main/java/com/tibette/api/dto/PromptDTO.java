package com.tibette.api.dto;

import com.tibette.api.entity.Prompt.PromptStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public class PromptDTO {

    public record PromptResponse(
        Long id,
        String content,
        List<String> tags,
        String posterName,
        PromptStatus status,
        String claimedByPenName,   // null se ninguém claimou
        Long resultingFanficId,    // null se ainda não virou fic
        LocalDateTime postedAt
    ) {}

    public record CreatePromptRequest(
        @NotBlank(message = "Conteúdo do prompt é obrigatório")
        @Size(max = 1000, message = "Prompt deve ter no máximo 1000 caracteres")
        String content,

        List<String> tags,

        // Para posts anônimos
        String posterName
    ) {}

    public record ClaimPromptRequest(
        @NotBlank(message = "ID da autora é obrigatório")
        Long authorId
    ) {}

    public record CompletePromptRequest(
        @NotBlank(message = "ID da fanfic resultante é obrigatório")
        Long fanficId
    ) {}
}
