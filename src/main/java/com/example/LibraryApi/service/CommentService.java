package com.example.LibraryApi.service;

import com.example.LibraryApi.web.dto.CommentRequestDto;
import com.example.LibraryApi.web.dto.CommentRespondDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CommentService {

    CommentRespondDto getCommentById(Long id);

    List<CommentRespondDto> getCommentsByBookId(Long bookId);

    List<CommentRespondDto> getRootCommentsByBookId(Long bookId);

    List<CommentRespondDto> getRepliesByCommentId(Long commentId);

    CommentRespondDto addComment(CommentRequestDto comment, Long userId);

    CommentRespondDto updateComment(Long commentId, CommentRequestDto comment, Long userId);

    void deleteComment(Long commentId, Long userId);

    boolean isCommentOwner(Long commentId, Long userId);

    Double getAverageRatingByBookId(Long bookId);

    Long getCommentCountByBookId(Long bookId);
}