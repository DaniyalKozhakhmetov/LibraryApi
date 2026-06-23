package com.example.LibraryApi.web.controllers;

import com.example.LibraryApi.service.CommentService;
import com.example.LibraryApi.web.dto.CommentRequestDto;
import com.example.LibraryApi.web.dto.CommentRespondDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommentRespondDto> getCommentById(@PathVariable Long id) {
        CommentRespondDto comment = commentService.getCommentById(id);
        return ResponseEntity.ok(comment);
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<CommentRespondDto>> getCommentsByBookId(@PathVariable Long bookId) {
        List<CommentRespondDto> comments = commentService.getCommentsByBookId(bookId);
        return ResponseEntity.ok(comments);
    }

    @GetMapping("/book/{bookId}/root")
    public ResponseEntity<List<CommentRespondDto>> getRootCommentsByBookId(@PathVariable Long bookId) {
        List<CommentRespondDto> comments = commentService.getRootCommentsByBookId(bookId);
        return ResponseEntity.ok(comments);
    }

    @GetMapping("/{commentId}/replies")
    public ResponseEntity<List<CommentRespondDto>> getRepliesByCommentId(@PathVariable Long commentId) {
        List<CommentRespondDto> replies = commentService.getRepliesByCommentId(commentId);
        return ResponseEntity.ok(replies);
    }

    @PostMapping
    public ResponseEntity<CommentRespondDto> addComment(
            @Valid @RequestBody CommentRequestDto comment,
            @RequestHeader("X-User-Id") Long userId) {
        CommentRespondDto savedComment = commentService.addComment(comment, userId);
        return ResponseEntity.ok(savedComment);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommentRespondDto> updateComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequestDto comment,
            @RequestHeader("X-User-Id") Long userId) {
        CommentRespondDto updatedComment = commentService.updateComment(id, comment, userId);
        return ResponseEntity.ok(updatedComment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        commentService.deleteComment(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/book/{bookId}/rating")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long bookId) {
        Double averageRating = commentService.getAverageRatingByBookId(bookId);
        return ResponseEntity.ok(averageRating);
    }

    @GetMapping("/book/{bookId}/count")
    public ResponseEntity<Long> getCommentCount(@PathVariable Long bookId) {
        Long count = commentService.getCommentCountByBookId(bookId);
        return ResponseEntity.ok(count);
    }
}