package com.example.LibraryApi.service.impl;

import com.example.LibraryApi.entity.*;
import com.example.LibraryApi.entity.enums.ReadingStatus;
import com.example.LibraryApi.repository.*;
import com.example.LibraryApi.web.dto.InteractionDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Handles all reader and content interactions:
 *   - Follow / unfollow an author
 *   - Like / unlike a book
 *   - Track reading progress (status + last page)
 */
@Service
@Transactional
public class InteractionService {

    private static final Logger log = LoggerFactory.getLogger(InteractionService.class);

    private final FollowRepository            followRepository;
    private final BookLikeRepository          bookLikeRepository;
    private final UserBookProgressRepository  progressRepository;
    private final UserRepository              userRepository;
    private final AuthorsRepository           authorsRepository;
    private final BookRepository              bookRepository;

    public InteractionService(FollowRepository followRepository,
                               BookLikeRepository bookLikeRepository,
                               UserBookProgressRepository progressRepository,
                               UserRepository userRepository,
                               AuthorsRepository authorsRepository,
                               BookRepository bookRepository) {
        this.followRepository    = followRepository;
        this.bookLikeRepository  = bookLikeRepository;
        this.progressRepository  = progressRepository;
        this.userRepository      = userRepository;
        this.authorsRepository   = authorsRepository;
        this.bookRepository      = bookRepository;
    }

    // FOLLOW

    public InteractionDto.FollowResponse follow(Long userId, Long authorId) {
        if (followRepository.existsByUserIdAndAuthorId(userId, authorId)) {
            return new InteractionDto.FollowResponse(true, followRepository.countByAuthorId(authorId));
        }
        UserEntity user = requireUser(userId);
        AuthorsEntity author = requireAuthor(authorId);
        followRepository.save(new FollowEntity(user, author));
        long count = followRepository.countByAuthorId(authorId);
        log.info("User {} followed author {}", userId, authorId);
        return new InteractionDto.FollowResponse(true, count);
    }

    public InteractionDto.FollowResponse unfollow(Long userId, Long authorId) {
        followRepository.deleteByUserIdAndAuthorId(userId, authorId);
        long count = followRepository.countByAuthorId(authorId);
        log.info("User {} unfollowed author {}", userId, authorId);
        return new InteractionDto.FollowResponse(false, count);
    }

    @Transactional(readOnly = true)
    public boolean isFollowing(Long userId, Long authorId) {
        return followRepository.existsByUserIdAndAuthorId(userId, authorId);
    }

    @Transactional(readOnly = true)
    public long followerCount(Long authorId) {
        return followRepository.countByAuthorId(authorId);
    }

    @Transactional(readOnly = true)
    public List<InteractionDto.AuthorFollowInfo> getFollowedAuthors(Long userId) {
        return followRepository.findByUserId(userId).stream()
                .map(f -> new InteractionDto.AuthorFollowInfo(
                        f.getAuthor().getId(),
                        f.getAuthor().getName(),
                        f.getAuthor().getNickname(),
                        f.getAuthor().getAvatarUrl(),
                        f.getFollowedAt()
                ))
                .toList();
    }

    // LIKE

    public InteractionDto.LikeResponse like(Long userId, Long bookId) {
        if (bookLikeRepository.existsByUserIdAndBookId(userId, bookId)) {
            return new InteractionDto.LikeResponse(true, bookLikeRepository.countByBookId(bookId));
        }
        UserEntity user = requireUser(userId);
        BookEntity book = requireBook(bookId);
        bookLikeRepository.save(new BookLikeEntity(user, book));
        long count = bookLikeRepository.countByBookId(bookId);
        log.info("User {} liked book {}", userId, bookId);
        return new InteractionDto.LikeResponse(true, count);
    }

    public InteractionDto.LikeResponse unlike(Long userId, Long bookId) {
        bookLikeRepository.deleteByUserIdAndBookId(userId, bookId);
        long count = bookLikeRepository.countByBookId(bookId);
        log.info("User {} unliked book {}", userId, bookId);
        return new InteractionDto.LikeResponse(false, count);
    }

    @Transactional(readOnly = true)
    public boolean isLiked(Long userId, Long bookId) {
        return bookLikeRepository.existsByUserIdAndBookId(userId, bookId);
    }

    @Transactional(readOnly = true)
    public long likeCount(Long bookId) {
        return bookLikeRepository.countByBookId(bookId);
    }

    @Transactional(readOnly = true)
    public List<InteractionDto.BookLikeInfo> getLikedBooks(Long userId) {
        return bookLikeRepository.findByUserId(userId).stream()
                .map(l -> new InteractionDto.BookLikeInfo(
                        l.getBook().getId(),
                        l.getBook().getTitle(),
                        l.getBook().getCoverImageUrl(),
                        l.getBook().getAuthor() != null ? l.getBook().getAuthor().getName() : null,
                        l.getLikedAt()
                ))
                .toList();
    }

    // READING PROGRESS

    public InteractionDto.ProgressResponse updateProgress(Long userId, Long bookId,
                                                           ReadingStatus status, Integer lastPage) {
        UserBookProgress progress = progressRepository
                .findByUserIdAndBookId(userId, bookId)
                .orElseGet(() -> {
                    UserBookProgress p = new UserBookProgress();
                    p.setUser(requireUser(userId));
                    p.setBook(requireBook(bookId));
                    return p;
                });

        if (status != null)   progress.setReadingStatus(status);
        if (lastPage != null) progress.setLastPage(lastPage);
        progress.setLastUpdated(LocalDateTime.now());

        UserBookProgress saved = progressRepository.save(progress);
        log.info("Progress user={} book={}: status={} page={}", userId, bookId, status, lastPage);
        return toProgressResponse(saved);
    }

    @Transactional(readOnly = true)
    public InteractionDto.ProgressResponse getProgress(Long userId, Long bookId) {
        return progressRepository.findByUserIdAndBookId(userId, bookId)
                .map(this::toProgressResponse)
                .orElseGet(() -> new InteractionDto.ProgressResponse(bookId, null, "NOT_STARTED", 0, null));
    }

    @Transactional(readOnly = true)
    public List<InteractionDto.ProgressResponse> getAllProgress(Long userId) {
        return progressRepository.findByUserId(userId).stream()
                .map(this::toProgressResponse)
                .toList();
    }

    // STATS

    @Transactional(readOnly = true)
    public InteractionDto.UserStats getStats(Long userId) {
        long booksRead     = progressRepository.countByUserIdAndReadingStatus(userId, ReadingStatus.COMPLETED);
        long booksReading  = progressRepository.countByUserIdAndReadingStatus(userId, ReadingStatus.READING);
        long booksOnHold   = progressRepository.countByUserIdAndReadingStatus(userId, ReadingStatus.ON_HOLD);
        long booksDropped  = progressRepository.countByUserIdAndReadingStatus(userId, ReadingStatus.DROPPED);
        long booksLiked    = bookLikeRepository.countByBookId(0L); // workaround — count by user below
        long liked         = bookLikeRepository.findByUserId(userId).size();
        long authorsFollowed = followRepository.countByUserId(userId);
        return new InteractionDto.UserStats(booksRead, booksReading, booksOnHold, booksDropped, liked, authorsFollowed);
    }

    // HELPERS

    private UserEntity requireUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    private AuthorsEntity requireAuthor(Long id) {
        return authorsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Author not found: " + id));
    }

    private BookEntity requireBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + id));
    }

    private InteractionDto.ProgressResponse toProgressResponse(UserBookProgress p) {
        return new InteractionDto.ProgressResponse(
                p.getBook().getId(),
                p.getBook().getTitle(),
                p.getReadingStatus() != null ? p.getReadingStatus().name() : "NOT_STARTED",
                p.getLastPage() != null ? p.getLastPage() : 0,
                p.getLastUpdated()
        );
    }
}
