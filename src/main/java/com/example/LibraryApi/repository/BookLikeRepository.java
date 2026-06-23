package com.example.LibraryApi.repository;

import com.example.LibraryApi.entity.BookLikeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookLikeRepository extends JpaRepository<BookLikeEntity, Long> {

    boolean existsByUserIdAndBookId(Long userId, Long bookId);

    long countByBookId(Long bookId);

    void deleteByUserIdAndBookId(Long userId, Long bookId);

    List<BookLikeEntity> findByUserId(Long userId);
}
