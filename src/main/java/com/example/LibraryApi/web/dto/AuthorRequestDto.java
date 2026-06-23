package com.example.LibraryApi.web.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthorRequestDto(
        @NotBlank(message = "Nickname is required")
        String nickname,

        @NotBlank(message = "Name is required")
        String name,

        String avatarUrl,

        String description
) {}