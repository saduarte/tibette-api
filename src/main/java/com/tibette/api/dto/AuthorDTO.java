package com.tibette.api.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthorDTO {

    public record AuthorResponse(
        Long id,
        String penName,
        String profileUrl,
        String bio,
        Long userId,         // se a autora tiver conta no sistema
        int fanficCount      // quantas fics aprovadas ela tem
    ) {}

    public record CreateAuthorRequest(
        @NotBlank(message = "Nome de caneta é obrigatório")
        String penName,

        String profileUrl,
        String bio
    ) {}

    public record UpdateAuthorRequest(
        String penName,
        String profileUrl,
        String bio
    ) {}
}
