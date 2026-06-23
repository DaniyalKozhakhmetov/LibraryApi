package com.example.LibraryApi.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Table(name = "comments")
@Entity
public class CommentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "rating")
    private Integer rating; // Оценка от 1 до 5 (опционально)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private BookEntity book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private CommentEntity parentComment; // Для вложенных комментариев

    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<CommentEntity> replies;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Конструкторы
    public CommentEntity() {}

    public CommentEntity(String content, BookEntity book, UserEntity user) {
        this.content = content;
        this.book = book;
        this.user = user;
    }

    public CommentEntity(String content, BookEntity book, UserEntity user, CommentEntity parentComment) {
        this.content = content;
        this.book = book;
        this.user = user;
        this.parentComment = parentComment;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) {
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        this.rating = rating;
    }

    public BookEntity getBook() { return book; }
    public void setBook(BookEntity book) { this.book = book; }

    public UserEntity getUser() { return user; }
    public void setUser(UserEntity user) { this.user = user; }

    public CommentEntity getParentComment() { return parentComment; }
    public void setParentComment(CommentEntity parentComment) { this.parentComment = parentComment; }

    public java.util.List<CommentEntity> getReplies() { return replies; }
    public void setReplies(java.util.List<CommentEntity> replies) { this.replies = replies; }
}