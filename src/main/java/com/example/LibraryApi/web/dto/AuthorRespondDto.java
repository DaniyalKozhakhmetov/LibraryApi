package com.example.LibraryApi.web.dto;

import com.example.LibraryApi.entity.AuthorsEntity;
import java.time.LocalDate;
import java.util.List;

public record AuthorRespondDto(
        Long id,
        String nickname,
        String name,
        LocalDate regDate, // Будет заполняться автоматически
        LocalDate lastSignIn,
        String avatarUrl,
        String description,
        List<BookInfoDto> books
) {
    public static AuthorRespondDto fromEntity(AuthorsEntity entity) {
        List<BookInfoDto> books = entity.getBooks() != null ?
                entity.getBooks().stream()
                        .map(book -> new BookInfoDto(
                                book.getId(),
                                book.getTitle(),
                                book.getPrice(),
                                book.getPublishDate(),
                                book.getCoverImageUrl()
                        ))
                        .toList() : List.of();

        return new AuthorRespondDto(
                entity.getId(),
                entity.getNickname(),
                entity.getName(),
                entity.getRegDate(), // Автоматически заполненная дата
                entity.getLastSignIn(),
                entity.getAvatarUrl(),
                entity.getDescription(),
                books
        );
    }
}