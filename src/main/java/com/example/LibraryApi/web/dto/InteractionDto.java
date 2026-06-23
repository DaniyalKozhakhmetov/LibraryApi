package com.example.LibraryApi.web.dto;

import com.example.LibraryApi.entity.enums.ReadingStatus;

import java.time.LocalDateTime;

public final class InteractionDto {

    private InteractionDto() {
    }

    public record FollowResponse(boolean following, long followerCount) {
    }

    public record AuthorFollowInfo(Long authorId, String name, String nickname,
                                   String avatarUrl, LocalDateTime followedAt) {
    }

    public record LikeResponse(boolean liked, long likeCount) {
    }

    public record BookLikeInfo(Long bookId, String title, String coverImageUrl,
                               String authorName, LocalDateTime likedAt) {
    }

    public record ProgressRequest(ReadingStatus status, Integer lastPage) {
    }

    public record ProgressResponse(Long bookId, String bookTitle, String status,
                                   Integer lastPage, LocalDateTime lastUpdated) {
    }

    public record UserStats(long booksRead, long booksReading, long booksOnHold,
                            long booksDropped, long booksLiked, long authorsFollowed) {
    }

    public record CreateDraftRequest(Long authorId, String title) {
    }
}
