package com.example.LibraryApi.service.impl;

import com.example.LibraryApi.entity.BookEntity;
import com.example.LibraryApi.entity.CommentEntity;
import com.example.LibraryApi.entity.UserEntity;
import com.example.LibraryApi.repository.BookRepository;
import com.example.LibraryApi.repository.CommentRepository;
import com.example.LibraryApi.repository.UserRepository;
import com.example.LibraryApi.service.CommentService;
import com.example.LibraryApi.web.dto.CommentRequestDto;
import com.example.LibraryApi.web.dto.CommentRespondDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private static final Logger log = LoggerFactory.getLogger(CommentServiceImpl.class);

    public CommentServiceImpl(CommentRepository commentRepository,
                              BookRepository bookRepository,
                              UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Override
    public CommentRespondDto getCommentById(Long id) {
        CommentEntity entity = commentRepository.findByIdWithUserAndBook(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        log.info("Comment id = {} has been fetched", id);
        return CommentRespondDto.fromEntity(entity);
    }

    @Override
    public List<CommentRespondDto> getCommentsByBookId(Long bookId) {
        List<CommentEntity> entities = commentRepository.findByBookIdWithUser(bookId);
        log.info("Fetched {} comments for book id = {}", entities.size(), bookId);
        return entities.stream()
                .map(CommentRespondDto::fromEntity)
                .toList();
    }

    @Override
    public List<CommentRespondDto> getRootCommentsByBookId(Long bookId) {
        List<CommentEntity> entities = commentRepository.findRootCommentsByBookId(bookId);
        log.info("Fetched {} root comments for book id = {}", entities.size(), bookId);
        return entities.stream()
                .map(CommentRespondDto::fromEntity)
                .toList();
    }

    @Override
    public List<CommentRespondDto> getRepliesByCommentId(Long commentId) {
        List<CommentEntity> entities = commentRepository.findByParentCommentIdOrderByCreatedAtAsc(commentId);
        log.info("Fetched {} replies for comment id = {}", entities.size(), commentId);
        return entities.stream()
                .map(CommentRespondDto::fromEntity)
                .toList();
    }

    @Override
    public CommentRespondDto addComment(CommentRequestDto commentDto, Long userId) {
        BookEntity book = bookRepository.findById(commentDto.bookId())
                .orElseThrow(() -> new RuntimeException("Book not found"));

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        CommentEntity comment = new CommentEntity(commentDto.content(), book, user);

        if (commentDto.rating() != null) {
            comment.setRating(commentDto.rating());
        }

        // Если это ответ на другой комментарий
        if (commentDto.parentCommentId() != null) {
            CommentEntity parentComment = commentRepository.findById(commentDto.parentCommentId())
                    .orElseThrow(() -> new RuntimeException("Parent comment not found"));

            // Проверяем, что родительский комментарий относится к той же книге
            if (!parentComment.getBook().getId().equals(book.getId())) {
                throw new RuntimeException("Parent comment must be for the same book");
            }

            comment.setParentComment(parentComment);
        }

        CommentEntity savedComment = commentRepository.save(comment);
        log.info("New comment added by user {} for book {}", userId, book.getId());

        return CommentRespondDto.fromEntity(savedComment);
    }

    @Override
    public CommentRespondDto updateComment(Long commentId, CommentRequestDto commentDto, Long userId) {
        CommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        // Проверяем, что пользователь - владелец комментария
        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("You can only update your own comments");
        }

        comment.setContent(commentDto.content());

        if (commentDto.rating() != null) {
            comment.setRating(commentDto.rating());
        }

        CommentEntity updatedComment = commentRepository.save(comment);
        log.info("Comment id = {} updated by user {}", commentId, userId);

        return CommentRespondDto.fromEntity(updatedComment);
    }

    @Override
    public void deleteComment(Long commentId, Long userId) {
        CommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        // Проверяем, что пользователь - владелец комментария
        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("You can only delete your own comments");
        }

        // Если есть ответы, удаляем их тоже (каскадно)
        commentRepository.delete(comment);
        log.info("Comment id = {} deleted by user {}", commentId, userId);
    }

    @Override
    public boolean isCommentOwner(Long commentId, Long userId) {
        CommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        return comment.getUser().getId().equals(userId);
    }

    @Override
    public Double getAverageRatingByBookId(Long bookId) {
        return commentRepository.findAverageRatingByBookId(bookId)
                .orElse(0.0);
    }

    @Override
    public Long getCommentCountByBookId(Long bookId) {
        return commentRepository.countByBookId(bookId);
    }
}