package com.example.LibraryApi.web.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CommentRespondDto(
        Long id,
        String content,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Integer rating,
        Long bookId,
        String bookTitle,
        Long userId,
        String username,
        String userAvatarUrl,
        Long parentCommentId,
        List<CommentRespondDto> replies
) {
    public static CommentRespondDto fromEntity(com.example.LibraryApi.entity.CommentEntity entity) {
        List<CommentRespondDto> replies = entity.getReplies() != null ?
                entity.getReplies().stream()
                        .map(CommentRespondDto::fromEntity)
                        .toList() : List.of();

        return new CommentRespondDto(
                entity.getId(),
                entity.getContent(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getRating(),
                entity.getBook().getId(),
                entity.getBook().getTitle(),
                entity.getUser().getId(),
                entity.getUser().getUsername(),
                entity.getUser().getAvatarUrl(),
                entity.getParentComment() != null ? entity.getParentComment().getId() : null,
                replies
        );
    }
}