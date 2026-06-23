package com.example.LibraryApi.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "book_likes",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_user_book_like",
        columnNames = {"user_id", "book_id"}
    ),
    indexes = {
        @Index(name = "idx_like_user", columnList = "user_id"),
        @Index(name = "idx_like_book", columnList = "book_id")
    }
)
public class BookLikeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private BookEntity book;

    @CreationTimestamp
    @Column(name = "liked_at", nullable = false, updatable = false)
    private LocalDateTime likedAt;

    public BookLikeEntity() {}

    public BookLikeEntity(UserEntity user, BookEntity book) {
        this.user = user;
        this.book = book;
    }

    public Long getId()               { return id; }
    public UserEntity getUser()       { return user; }
    public BookEntity getBook()       { return book; }
    public LocalDateTime getLikedAt() { return likedAt; }

    public void setUser(UserEntity user) { this.user = user; }
    public void setBook(BookEntity book) { this.book = book; }
}
