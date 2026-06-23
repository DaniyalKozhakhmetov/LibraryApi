package com.example.LibraryApi.entity;

import com.example.LibraryApi.entity.enums.BookStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "books", indexes = {
        @Index(name = "idx_book_title", columnList = "title"),
        @Index(name = "idx_book_author", columnList = "author_id"),
        @Index(name = "idx_book_status", columnList = "status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "publish_date")
    private LocalDate publishDate;

    @Column(name = "last_modified_date")
    private LocalDate lastModifiedDate;

    @Column(name = "cover_image_url", length = 1000)
    private String coverImageUrl;

    @Column(name = "file_url", length = 1000)
    private String fileUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private BookStatus status = BookStatus.DRAFT;

    @Column(name = "is_published")
    private boolean published;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private AuthorsEntity author;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "book_genres", joinColumns = @JoinColumn(name = "book_id"))
    @Column(name = "genre")
    @BatchSize(size = 50)
    @Builder.Default
    private Set<String> genres = new HashSet<>();

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 20)
    @Builder.Default
    private List<CommentEntity> userComments = new ArrayList<>();

    @Column(name = "view_count")
    @Builder.Default
    private Long viewCount = 0L;

    @Column(name = "download_count")
    @Builder.Default
    private Long downloadCount = 0L;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    // Domain methods
    public void incrementViewCount() {
        if (this.viewCount == null) this.viewCount = 0L;
        this.viewCount++;
    }

    public void incrementDownloadCount() {
        if (this.downloadCount == null) this.downloadCount = 0L;
        this.downloadCount++;
    }

    public void publish() {
        this.published = true;
        this.publishedAt = LocalDateTime.now();
        this.status = BookStatus.ACTIVE;
        this.lastModifiedDate = java.time.LocalDate.now();
    }

    public void archive() {
        this.status = BookStatus.ARCHIVED;
        this.published = false;
        this.lastModifiedDate = java.time.LocalDate.now();
    }
}
