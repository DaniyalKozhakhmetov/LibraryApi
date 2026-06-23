package com.example.LibraryApi.repository;

import com.example.LibraryApi.entity.BookEntity;
import com.example.LibraryApi.entity.enums.BookStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<BookEntity, Long> {

    @EntityGraph(attributePaths = {"author", "genres"})
    @Query("SELECT b FROM BookEntity b WHERE b.id = :id")
    Optional<BookEntity> findByIdWithAuthor(@Param("id") Long id);

    @EntityGraph(attributePaths = {"author"})
    @Query("SELECT DISTINCT b FROM BookEntity b LEFT JOIN FETCH b.author")
    List<BookEntity> findAllWithAuthor();

    @EntityGraph(attributePaths = {"author"})
    @Query("SELECT b FROM BookEntity b WHERE b.status = :status")
    List<BookEntity> findByStatus(@Param("status") BookStatus status);

    @EntityGraph(attributePaths = {"author"})
    @Query("SELECT b FROM BookEntity b WHERE b.author.id = :authorId")
    List<BookEntity> findByAuthorId(@Param("authorId") Long authorId);

    @Query("SELECT COUNT(b) > 0 FROM BookEntity b WHERE b.title = :title AND b.author.id = :authorId")
    boolean existsByTitleAndAuthor(@Param("title") String title, @Param("authorId") Long authorId);
}
