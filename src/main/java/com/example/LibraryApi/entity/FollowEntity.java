package com.example.LibraryApi.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "author_follows",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_user_author_follow",
        columnNames = {"user_id", "author_id"}
    ),
    indexes = {
        @Index(name = "idx_follow_user",   columnList = "user_id"),
        @Index(name = "idx_follow_author", columnList = "author_id")
    }
)
public class FollowEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private AuthorsEntity author;

    @CreationTimestamp
    @Column(name = "followed_at", nullable = false, updatable = false)
    private LocalDateTime followedAt;

    public FollowEntity() {}

    public FollowEntity(UserEntity user, AuthorsEntity author) {
        this.user   = user;
        this.author = author;
    }

    public Long getId()                  { return id; }
    public UserEntity getUser()          { return user; }
    public AuthorsEntity getAuthor()     { return author; }
    public LocalDateTime getFollowedAt() { return followedAt; }

    public void setUser(UserEntity user)        { this.user = user; }
    public void setAuthor(AuthorsEntity author) { this.author = author; }
}
