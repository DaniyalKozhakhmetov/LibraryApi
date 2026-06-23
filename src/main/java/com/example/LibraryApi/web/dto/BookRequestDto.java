package com.example.LibraryApi.web.dto;

import com.example.LibraryApi.entity.BookEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record BookRequestDto(
        @NotBlank(message = "Title is required")
        String title,

        @Positive(message = "Price must be positive")
        BigDecimal price,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate publishDate,

        String coverImageUrl,

        String fileUrl,

        String description,

        String status,

        Set<String> genres,

        Long authorId
) {
    public static BookRequestDto fromEntity(BookEntity entity) {
        return new BookRequestDto(
                entity.getTitle(),
                entity.getPrice(),
                entity.getPublishDate(),
                entity.getCoverImageUrl(),
                entity.getFileUrl(),
                entity.getDescription(),
                entity.getStatus() != null ? entity.getStatus().toString() : null,
                entity.getGenres(),
                entity.getAuthor() != null ? entity.getAuthor().getId() : null
        );
    }
}
