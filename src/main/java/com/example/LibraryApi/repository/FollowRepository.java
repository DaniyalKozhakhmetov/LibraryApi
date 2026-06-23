package com.example.LibraryApi.repository;

import com.example.LibraryApi.entity.FollowEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FollowRepository extends JpaRepository<FollowEntity, Long> {

    boolean existsByUserIdAndAuthorId(Long userId, Long authorId);

    long countByAuthorId(Long authorId);

    long countByUserId(Long userId);

    void deleteByUserIdAndAuthorId(Long userId, Long authorId);

    List<FollowEntity> findByUserId(Long userId);
}
