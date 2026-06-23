package com.example.LibraryApi.web.dto;

import com.example.LibraryApi.entity.BookEntity;
import com.example.LibraryApi.entity.CommentEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record BookRespondDto(
        Long id,
        String title,
        BigDecimal price,
        LocalDate publishDate,
        LocalDate lastModifiedDate,
        String coverImageUrl,
        String fileUrl,
        String description,
        String status,
        Set<String> genres,
        Long authorId,
        String authorName,
        Long commentCount,
        Double averageRating
) {
    public static BookRespondDto fromEntity(BookEntity entity) {
        var comments = entity.getUserComments();
        Long commentCount = comments != null ? (long) comments.size() : 0L;

        Double averageRating = comments != null ?
                comments.stream()
                        .filter(c -> c.getRating() != null)
                        .mapToInt(CommentEntity::getRating)
                        .average()
                        .orElse(0.0) : 0.0;

        return new BookRespondDto(
                entity.getId(),
                entity.getTitle(),
                entity.getPrice(),
                entity.getPublishDate(),
                entity.getLastModifiedDate(),
                entity.getCoverImageUrl(),
                entity.getFileUrl(),
                entity.getDescription(),
                entity.getStatus() != null ? entity.getStatus().toString() : null,
                entity.getGenres(),
                entity.getAuthor() != null ? entity.getAuthor().getId() : null,
                entity.getAuthor() != null ? entity.getAuthor().getName() : null,
                commentCount,
                averageRating
        );
    }
}
