package com.example.LibraryApi.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "users")
@Entity
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;   // stored as BCrypt hash

    @Column(name = "avatar_url", length = 1000)
    private String avatarUrl;

    @Column(name = "session_token", length = 512)
    private String sessionToken;   // simple token stored in DB

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CommentEntity> comments = new ArrayList<>();

    public UserEntity() {}

    public UserEntity(String username, String email, String password) {
        this.username = username;
        this.email    = email;
        this.password = password;
    }

    // Getters
    public Long getId()             { return id; }
    public String getUsername()     { return username; }
    public String getEmail()        { return email; }
    public String getPassword()     { return password; }
    public String getAvatarUrl()    { return avatarUrl; }
    public String getSessionToken() { return sessionToken; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<CommentEntity> getComments() { return comments; }

    // Setters
    public void setId(Long id)                     { this.id = id; }
    public void setUsername(String username)       { this.username = username; }
    public void setEmail(String email)             { this.email = email; }
    public void setPassword(String password)       { this.password = password; }
    public void setAvatarUrl(String avatarUrl)     { this.avatarUrl = avatarUrl; }
    public void setSessionToken(String token)      { this.sessionToken = token; }
    public void setComments(List<CommentEntity> c) { this.comments = c; }
}
