package com.example.LibraryApi.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommentRequestDto(
        @NotBlank(message = "Comment content is required")
        @Size(min = 1, max = 1000, message = "Comment must be between 1 and 1000 characters")
        String content,

        Integer rating, // 1-5, опционально

        @NotNull(message = "Book ID is required")
        Long bookId,

        Long parentCommentId // Для ответов на комментарии (опционально)
) {}