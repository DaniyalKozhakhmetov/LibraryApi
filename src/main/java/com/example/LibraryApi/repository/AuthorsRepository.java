package com.example.LibraryApi.repository;

import com.example.LibraryApi.entity.AuthorsEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthorsRepository extends JpaRepository<AuthorsEntity, Long> {
    @EntityGraph(attributePaths = {"books"})
    @Query("SELECT a FROM AuthorsEntity a LEFT JOIN FETCH a.books WHERE a.id = :id")
    Optional<AuthorsEntity> findByIdWithBooks(Long id);

    @EntityGraph(attributePaths = {"books"})
    @Query("SELECT DISTINCT a FROM AuthorsEntity a LEFT JOIN FETCH a.books")
    List<AuthorsEntity> findAllWithBooks();
}
