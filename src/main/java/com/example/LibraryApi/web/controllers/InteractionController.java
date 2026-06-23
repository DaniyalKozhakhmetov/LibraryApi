package com.example.LibraryApi.web.controllers;

import com.example.LibraryApi.entity.enums.ReadingStatus;
import com.example.LibraryApi.service.impl.InteractionService;
import com.example.LibraryApi.web.dto.InteractionDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * All reader and content interaction endpoints.
 *
 * Authentication: every request must carry  Authorization: Bearer {token}
 * AND the resolved user-id in the custom header  X-User-Id: {id}
 *
 * Follow:
 *   POST   /api/interactions/follow/{authorId}
 *   DELETE /api/interactions/follow/{authorId}
 *   GET    /api/interactions/follow/{authorId}/status
 *   GET    /api/interactions/follow/{authorId}/count
 *   GET    /api/interactions/following
 *
 * Like:
 *   POST   /api/interactions/like/{bookId}
 *   DELETE /api/interactions/like/{bookId}
 *   GET    /api/interactions/like/{bookId}/status
 *   GET    /api/interactions/like/{bookId}/count
 *   GET    /api/interactions/liked-books
 *
 * Reading progress:
 *   PUT    /api/interactions/progress/{bookId}
 *   GET    /api/interactions/progress/{bookId}
 *   GET    /api/interactions/progress
 *
 * Stats:
 *   GET    /api/interactions/stats
 */
@RestController
@RequestMapping("/api/interactions")
@CrossOrigin(origins = "*")
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    // FOLLOW
    @PostMapping("/follow/{authorId}")
    public ResponseEntity<InteractionDto.FollowResponse> follow(
            @PathVariable Long authorId,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(interactionService.follow(userId, authorId));
    }

    @DeleteMapping("/follow/{authorId}")
    public ResponseEntity<InteractionDto.FollowResponse> unfollow(
            @PathVariable Long authorId,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(interactionService.unfollow(userId, authorId));
    }

    @GetMapping("/follow/{authorId}/status")
    public ResponseEntity<Map<String, Boolean>> followStatus(
            @PathVariable Long authorId,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(
                Map.of("following", interactionService.isFollowing(userId, authorId)));
    }

    @GetMapping("/follow/{authorId}/count")
    public ResponseEntity<Map<String, Long>> followerCount(@PathVariable Long authorId) {
        return ResponseEntity.ok(Map.of("count", interactionService.followerCount(authorId)));
    }

    @GetMapping("/following")
    public ResponseEntity<List<InteractionDto.AuthorFollowInfo>> getFollowing(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(interactionService.getFollowedAuthors(userId));
    }

    // LIKE
    @PostMapping("/like/{bookId}")
    public ResponseEntity<InteractionDto.LikeResponse> like(
            @PathVariable Long bookId,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(interactionService.like(userId, bookId));
    }

    @DeleteMapping("/like/{bookId}")
    public ResponseEntity<InteractionDto.LikeResponse> unlike(
            @PathVariable Long bookId,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(interactionService.unlike(userId, bookId));
    }

    @GetMapping("/like/{bookId}/status")
    public ResponseEntity<Map<String, Boolean>> likeStatus(
            @PathVariable Long bookId,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(Map.of("liked", interactionService.isLiked(userId, bookId)));
    }

    @GetMapping("/like/{bookId}/count")
    public ResponseEntity<Map<String, Long>> likeCount(@PathVariable Long bookId) {
        return ResponseEntity.ok(Map.of("count", interactionService.likeCount(bookId)));
    }

    @GetMapping("/liked-books")
    public ResponseEntity<List<InteractionDto.BookLikeInfo>> getLikedBooks(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(interactionService.getLikedBooks(userId));
    }

    // READING PROGRESS
    @PutMapping("/progress/{bookId}")
    public ResponseEntity<InteractionDto.ProgressResponse> updateProgress(
            @PathVariable Long bookId,
            @Valid @RequestBody InteractionDto.ProgressRequest request,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(
                interactionService.updateProgress(userId, bookId,
                        request.status(), request.lastPage()));
    }

    @GetMapping("/progress/{bookId}")
    public ResponseEntity<InteractionDto.ProgressResponse> getProgress(
            @PathVariable Long bookId,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(interactionService.getProgress(userId, bookId));
    }

    @GetMapping("/progress")
    public ResponseEntity<List<InteractionDto.ProgressResponse>> getAllProgress(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(interactionService.getAllProgress(userId));
    }

    // STATS
    @GetMapping("/stats")
    public ResponseEntity<InteractionDto.UserStats> getStats(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(interactionService.getStats(userId));
    }
}
