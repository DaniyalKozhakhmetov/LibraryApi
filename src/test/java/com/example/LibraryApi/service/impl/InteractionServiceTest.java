package com.example.LibraryApi.service.impl;

import com.example.LibraryApi.entity.*;
import com.example.LibraryApi.entity.enums.ReadingStatus;
import com.example.LibraryApi.repository.*;
import com.example.LibraryApi.web.dto.InteractionDto;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InteractionService")
class InteractionServiceTest {

    @Mock FollowRepository           followRepository;
    @Mock BookLikeRepository         bookLikeRepository;
    @Mock UserBookProgressRepository progressRepository;
    @Mock UserRepository             userRepository;
    @Mock AuthorsRepository          authorsRepository;
    @Mock BookRepository             bookRepository;

    @InjectMocks InteractionService sut;

    private UserEntity    user;
    private AuthorsEntity author;
    private BookEntity    book;

    @BeforeEach
    void setUp() {
        user = new UserEntity("reader", "reader@test.com", "hash");
        user.setId(1L);

        author = new AuthorsEntity();
        author.setId(10L);
        author.setName("Лев Толстой");
        author.setNickname("tolstoy");

        book = new BookEntity();
        book.setId(20L);
        book.setTitle("Война и мир");
        book.setAuthor(author);
    }

    // FOLLOW

    @Nested @DisplayName("follow()")
    class Follow {

        @Test @DisplayName("saves FollowEntity and returns following=true")
        void follow_saves() {
            BDDMockito.given(followRepository.existsByUserIdAndAuthorId(1L, 10L)).willReturn(false);
            BDDMockito.given(userRepository.findById(1L)).willReturn(Optional.of(user));
            BDDMockito.given(authorsRepository.findById(10L)).willReturn(Optional.of(author));
            BDDMockito.given(followRepository.save(ArgumentMatchers.any())).willReturn(new FollowEntity(user, author));
            BDDMockito.given(followRepository.countByAuthorId(10L)).willReturn(1L);

            InteractionDto.FollowResponse resp = sut.follow(1L, 10L);

            assertThat(resp.following()).isTrue();
            assertThat(resp.followerCount()).isEqualTo(1L);
            BDDMockito.then(followRepository).should().save(ArgumentMatchers.any(FollowEntity.class));
        }

        @Test @DisplayName("idempotent — does not save twice")
        void follow_idempotent() {
            BDDMockito.given(followRepository.existsByUserIdAndAuthorId(1L, 10L)).willReturn(true);
            BDDMockito.given(followRepository.countByAuthorId(10L)).willReturn(5L);

            sut.follow(1L, 10L);

            BDDMockito.then(followRepository).should(Mockito.never()).save(ArgumentMatchers.any());
        }

        @Test @DisplayName("throws when user not found")
        void follow_userNotFound() {
            BDDMockito.given(followRepository.existsByUserIdAndAuthorId(999L, 10L)).willReturn(false);
            BDDMockito.given(userRepository.findById(999L)).willReturn(Optional.empty());

            Assertions.assertThatThrownBy(() -> sut.follow(999L, 10L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("User not found");
        }

        @Test @DisplayName("throws when author not found")
        void follow_authorNotFound() {
            BDDMockito.given(followRepository.existsByUserIdAndAuthorId(1L, 999L)).willReturn(false);
            BDDMockito.given(userRepository.findById(1L)).willReturn(Optional.of(user));
            BDDMockito.given(authorsRepository.findById(999L)).willReturn(Optional.empty());

            Assertions.assertThatThrownBy(() -> sut.follow(1L, 999L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Author not found");
        }
    }

    @Nested @DisplayName("unfollow()")
    class Unfollow {

        @Test @DisplayName("deletes row and returns following=false")
        void unfollow_deletes() {
            BDDMockito.given(followRepository.countByAuthorId(10L)).willReturn(2L);

            InteractionDto.FollowResponse resp = sut.unfollow(1L, 10L);

            assertThat(resp.following()).isFalse();
            assertThat(resp.followerCount()).isEqualTo(2L);
            BDDMockito.then(followRepository).should().deleteByUserIdAndAuthorId(1L, 10L);
        }

        @Test @DisplayName("safe to call when not following (no error)")
        void unfollow_notFollowing_noError() {
            BDDMockito.given(followRepository.countByAuthorId(10L)).willReturn(0L);
            Assertions.assertThatCode(() -> sut.unfollow(1L, 10L)).doesNotThrowAnyException();
        }
    }

    @Nested @DisplayName("isFollowing() / followerCount()")
    class FollowQueries {

        @Test @DisplayName("delegates to repository correctly")
        void isFollowing_true() {
            BDDMockito.given(followRepository.existsByUserIdAndAuthorId(1L, 10L)).willReturn(true);
            assertThat(sut.isFollowing(1L, 10L)).isTrue();
        }

        @Test @DisplayName("followerCount returns value from repository")
        void followerCount() {
            BDDMockito.given(followRepository.countByAuthorId(10L)).willReturn(42L);
            assertThat(sut.followerCount(10L)).isEqualTo(42L);
        }

        @Test @DisplayName("getFollowedAuthors maps all fields")
        void getFollowedAuthors_maps() {
            FollowEntity f = new FollowEntity(user, author);
            BDDMockito.given(followRepository.findByUserId(1L)).willReturn(List.of(f));

            List<InteractionDto.AuthorFollowInfo> result = sut.getFollowedAuthors(1L);

            Assertions.assertThat(result).hasSize(1);
            assertThat(result.get(0).authorId()).isEqualTo(10L);
            assertThat(result.get(0).name()).isEqualTo("Лев Толстой");
        }
    }

    // LIKE

    @Nested @DisplayName("like()")
    class Like {

        @Test @DisplayName("saves BookLikeEntity and returns liked=true")
        void like_saves() {
            BDDMockito.given(bookLikeRepository.existsByUserIdAndBookId(1L, 20L)).willReturn(false);
            BDDMockito.given(userRepository.findById(1L)).willReturn(Optional.of(user));
            BDDMockito.given(bookRepository.findById(20L)).willReturn(Optional.of(book));
            BDDMockito.given(bookLikeRepository.save(ArgumentMatchers.any())).willReturn(new BookLikeEntity(user, book));
            BDDMockito.given(bookLikeRepository.countByBookId(20L)).willReturn(1L);

            InteractionDto.LikeResponse resp = sut.like(1L, 20L);

            assertThat(resp.liked()).isTrue();
            assertThat(resp.likeCount()).isEqualTo(1L);
            BDDMockito.then(bookLikeRepository).should().save(ArgumentMatchers.any(BookLikeEntity.class));
        }

        @Test @DisplayName("idempotent — returns liked=true without saving again")
        void like_idempotent() {
            BDDMockito.given(bookLikeRepository.existsByUserIdAndBookId(1L, 20L)).willReturn(true);
            BDDMockito.given(bookLikeRepository.countByBookId(20L)).willReturn(10L);

            sut.like(1L, 20L);

            BDDMockito.then(bookLikeRepository).should(Mockito.never()).save(ArgumentMatchers.any());
        }

        @Test @DisplayName("throws when book not found")
        void like_bookNotFound() {
            BDDMockito.given(bookLikeRepository.existsByUserIdAndBookId(1L, 999L)).willReturn(false);
            BDDMockito.given(userRepository.findById(1L)).willReturn(Optional.of(user));
            BDDMockito.given(bookRepository.findById(999L)).willReturn(Optional.empty());

            Assertions.assertThatThrownBy(() -> sut.like(1L, 999L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Book not found");
        }
    }

    @Nested @DisplayName("unlike()")
    class Unlike {

        @Test @DisplayName("deletes row and returns liked=false")
        void unlike_deletes() {
            BDDMockito.given(bookLikeRepository.countByBookId(20L)).willReturn(3L);

            InteractionDto.LikeResponse resp = sut.unlike(1L, 20L);

            assertThat(resp.liked()).isFalse();
            BDDMockito.then(bookLikeRepository).should().deleteByUserIdAndBookId(1L, 20L);
        }
    }

    // READING PROGRESS

    @Nested @DisplayName("updateProgress()")
    class Progress {

        @Test @DisplayName("creates new record when none exists")
        void creates_progress() {
            BDDMockito.given(progressRepository.findByUserIdAndBookId(1L, 20L)).willReturn(Optional.empty());
            BDDMockito.given(userRepository.findById(1L)).willReturn(Optional.of(user));
            BDDMockito.given(bookRepository.findById(20L)).willReturn(Optional.of(book));
            BDDMockito.given(progressRepository.save(ArgumentMatchers.any())).willAnswer(inv -> inv.getArgument(0));

            InteractionDto.ProgressResponse resp =
                    sut.updateProgress(1L, 20L, ReadingStatus.READING, 42);

            assertThat(resp.status()).isEqualTo("READING");
            assertThat(resp.lastPage()).isEqualTo(42);
            BDDMockito.then(progressRepository).should().save(ArgumentMatchers.any(UserBookProgress.class));
        }

        @Test @DisplayName("updates existing record")
        void updates_existing() {
            UserBookProgress existing = new UserBookProgress();
            existing.setUser(user); existing.setBook(book);
            existing.setReadingStatus(ReadingStatus.READING);
            existing.setLastPage(10);

            BDDMockito.given(progressRepository.findByUserIdAndBookId(1L, 20L)).willReturn(Optional.of(existing));
            BDDMockito.given(progressRepository.save(ArgumentMatchers.any())).willAnswer(inv -> inv.getArgument(0));

            InteractionDto.ProgressResponse resp =
                    sut.updateProgress(1L, 20L, ReadingStatus.COMPLETED, 620);

            assertThat(resp.status()).isEqualTo("COMPLETED");
            assertThat(resp.lastPage()).isEqualTo(620);
        }

        @Test @DisplayName("updating only page — preserves existing status")
        void updatePageOnly() {
            UserBookProgress existing = new UserBookProgress();
            existing.setUser(user); existing.setBook(book);
            existing.setReadingStatus(ReadingStatus.READING);
            existing.setLastPage(100);

            BDDMockito.given(progressRepository.findByUserIdAndBookId(1L, 20L)).willReturn(Optional.of(existing));
            BDDMockito.given(progressRepository.save(ArgumentMatchers.any())).willAnswer(inv -> inv.getArgument(0));

            sut.updateProgress(1L, 20L, null, 150);

            Assertions.assertThat(existing.getReadingStatus()).isEqualTo(ReadingStatus.READING);
            Assertions.assertThat(existing.getLastPage()).isEqualTo(150);
        }
    }

    @Nested @DisplayName("getProgress()")
    class GetProgress {

        @Test @DisplayName("returns NOT_STARTED with page=0 when no record")
        void returns_not_started() {
            BDDMockito.given(progressRepository.findByUserIdAndBookId(1L, 20L)).willReturn(Optional.empty());

            InteractionDto.ProgressResponse resp = sut.getProgress(1L, 20L);

            assertThat(resp.status()).isEqualTo("NOT_STARTED");
            assertThat(resp.lastPage()).isEqualTo(0);
        }

        @Test @DisplayName("getAllProgress maps all records")
        void getAllProgress_maps() {
            UserBookProgress p = new UserBookProgress();
            p.setUser(user); p.setBook(book);
            p.setReadingStatus(ReadingStatus.READING); p.setLastPage(100);

            BDDMockito.given(progressRepository.findByUserId(1L)).willReturn(List.of(p));

            List<InteractionDto.ProgressResponse> all = sut.getAllProgress(1L);
            Assertions.assertThat(all).hasSize(1);
            assertThat(all.get(0).bookTitle()).isEqualTo("Война и мир");
        }
    }
}
