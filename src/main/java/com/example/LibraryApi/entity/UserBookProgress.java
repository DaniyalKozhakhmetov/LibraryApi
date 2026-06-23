package com.example.LibraryApi.entity;

import com.example.LibraryApi.entity.enums.ReadingStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "user_book_progress",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_user_book_progress",
        columnNames = {"user_id", "book_id"}
    ),
    indexes = {
        @Index(name = "idx_progress_user", columnList = "user_id"),
        @Index(name = "idx_progress_book", columnList = "book_id")
    }
)
public class UserBookProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private BookEntity book;

    @Enumerated(EnumType.STRING)
    @Column(name = "reading_status", nullable = false)
    private ReadingStatus readingStatus = ReadingStatus.NOT_STARTED;

    @Column(name = "last_page")
    private Integer lastPage = 0;

    @UpdateTimestamp
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    public UserBookProgress() {}

    public Long getId()                      { return id; }
    public UserEntity getUser()              { return user; }
    public BookEntity getBook()              { return book; }
    public ReadingStatus getReadingStatus()  { return readingStatus; }
    public Integer getLastPage()             { return lastPage; }
    public LocalDateTime getLastUpdated()    { return lastUpdated; }

    public void setUser(UserEntity user)                { this.user = user; }
    public void setBook(BookEntity book)                { this.book = book; }
    public void setReadingStatus(ReadingStatus status)  { this.readingStatus = status; }
    public void setLastPage(Integer lastPage)           { this.lastPage = lastPage; }
    public void setLastUpdated(LocalDateTime dt)        { this.lastUpdated = dt; }
}
