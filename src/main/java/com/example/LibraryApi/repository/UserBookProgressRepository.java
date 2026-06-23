package com.example.LibraryApi.repository;

import com.example.LibraryApi.entity.UserBookProgress;
import com.example.LibraryApi.entity.enums.ReadingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserBookProgressRepository extends JpaRepository<UserBookProgress, Long> {

    Optional<UserBookProgress> findByUserIdAndBookId(Long userId, Long bookId);

    List<UserBookProgress> findByUserId(Long userId);

    long countByUserIdAndReadingStatus(Long userId, ReadingStatus readingStatus);
}
