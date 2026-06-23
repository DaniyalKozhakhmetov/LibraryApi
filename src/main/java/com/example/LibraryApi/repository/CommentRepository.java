package com.example.LibraryApi.repository;


import com.example.LibraryApi.entity.CommentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    // Найти все комментарии к книге
    List<CommentEntity> findByBookIdOrderByCreatedAtDesc(Long bookId);

    // Найти все комментарии пользователя
    List<CommentEntity> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Найти главные комментарии (без родителя)
    @Query("SELECT c FROM CommentEntity c WHERE c.book.id = :bookId AND c.parentComment IS NULL ORDER BY c.createdAt DESC")
    List<CommentEntity> findRootCommentsByBookId(Long bookId);

    // Найти ответы на конкретный комментарий
    List<CommentEntity> findByParentCommentIdOrderByCreatedAtAsc(Long parentCommentId);

    // Найти комментарий с пользователем и книгой
    @Query("SELECT c FROM CommentEntity c LEFT JOIN FETCH c.user LEFT JOIN FETCH c.book WHERE c.id = :id")
    Optional<CommentEntity> findByIdWithUserAndBook(Long id);

    // Найти комментарии к книге с пользователями
    @Query("SELECT c FROM CommentEntity c LEFT JOIN FETCH c.user WHERE c.book.id = :bookId ORDER BY c.createdAt DESC")
    List<CommentEntity> findByBookIdWithUser(Long bookId);

    // Получить средний рейтинг книги
    @Query("SELECT AVG(c.rating) FROM CommentEntity c WHERE c.book.id = :bookId AND c.rating IS NOT NULL")
    Optional<Double> findAverageRatingByBookId(Long bookId);

    // Количество комментариев к книге
    Long countByBookId(Long bookId);
}