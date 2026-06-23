package com.example.LibraryApi.service.impl;

import com.example.LibraryApi.entity.*;
import com.example.LibraryApi.entity.enums.BookStatus;
import com.example.LibraryApi.repository.*;
import com.example.LibraryApi.service.GoogleDriveService;
import com.example.LibraryApi.web.dto.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import org.assertj.core.api.Assertions;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

//  BookDraftServiceTest

@ExtendWith(MockitoExtension.class)
@DisplayName("BookDraftService")
class BookDraftServiceTest {

    @Mock BookRepository     bookRepository;
    @Mock AuthorsRepository  authorsRepository;
    @Mock GoogleDriveService driveService;
    @InjectMocks BookDraftService sut;

    private AuthorsEntity author;
    private BookEntity    book;

    @BeforeEach
    void setUp() {
        author = new AuthorsEntity();
        author.setId(5L);
        author.setName("Антон Чехов");

        book = new BookEntity();
        book.setId(99L);
        book.setTitle("Черновик");
        book.setStatus(BookStatus.DRAFT);
        book.setAuthor(author);
        book.setGenres(new HashSet<>());
    }

    @Test @DisplayName("createEmptyDraft — uses provided title")
    void createDraft_withTitle() {
        BDDMockito.given(authorsRepository.findById(5L)).willReturn(Optional.of(author));
        BDDMockito.given(bookRepository.save(ArgumentMatchers.any())).willAnswer(inv -> { BookEntity b = inv.getArgument(0); b.setId(100L); return b; });

        BookRespondDto dto = sut.createEmptyDraft(new InteractionDto.CreateDraftRequest(5L, "Мой черновик"));

        Assertions.assertThat(dto.title()).isEqualTo("Мой черновик");
        Assertions.assertThat(dto.status()).isEqualTo("DRAFT");
    }

    @Test @DisplayName("createEmptyDraft — defaults title when null")
    void createDraft_defaultTitle() {
        BDDMockito.given(authorsRepository.findById(5L)).willReturn(Optional.of(author));
        BDDMockito.given(bookRepository.save(ArgumentMatchers.any())).willAnswer(inv -> { BookEntity b = inv.getArgument(0); b.setId(101L); return b; });

        BookRespondDto dto = sut.createEmptyDraft(new InteractionDto.CreateDraftRequest(5L, null));

        Assertions.assertThat(dto.title()).isEqualTo("Новая книга");
    }

    @Test @DisplayName("createEmptyDraft — defaults title when blank string")
    void createDraft_blankTitle() {
        BDDMockito.given(authorsRepository.findById(5L)).willReturn(Optional.of(author));
        BDDMockito.given(bookRepository.save(ArgumentMatchers.any())).willAnswer(inv -> { BookEntity b = inv.getArgument(0); b.setId(102L); return b; });

        BookRespondDto dto = sut.createEmptyDraft(new InteractionDto.CreateDraftRequest(5L, "   "));

        Assertions.assertThat(dto.title()).isEqualTo("Новая книга");
    }

    @Test @DisplayName("createEmptyDraft — throws when author not found")
    void createDraft_authorMissing() {
        BDDMockito.given(authorsRepository.findById(999L)).willReturn(Optional.empty());
        Assertions.assertThatThrownBy(() -> sut.createEmptyDraft(new InteractionDto.CreateDraftRequest(999L, "T")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Author not found");
    }

    @Test @DisplayName("uploadBookFile — promotes DRAFT to ACTIVE after upload")
    void uploadBookFile_promotesToActive() throws IOException {
        BDDMockito.given(bookRepository.findById(99L)).willReturn(Optional.of(book));
        BDDMockito.given(driveService.uploadFile(ArgumentMatchers.any(), ArgumentMatchers.eq("book-files"))).willReturn("https://drive/file1");
        BDDMockito.given(bookRepository.save(ArgumentMatchers.any())).willAnswer(inv -> inv.getArgument(0));

        MockMultipartFile file = new MockMultipartFile("file", "book.pdf", "application/pdf", new byte[10]);
        BookRespondDto dto = sut.uploadBookFile(99L, file);

        Assertions.assertThat(dto.fileUrl()).isEqualTo("https://drive/file1");
        Assertions.assertThat(dto.status()).isEqualTo("ACTIVE");   // promoted
    }

    @Test @DisplayName("uploadBookFile — already ACTIVE book stays ACTIVE")
    void uploadBookFile_activeStaysActive() throws IOException {
        book.publish();  // set ACTIVE
        BDDMockito.given(bookRepository.findById(99L)).willReturn(Optional.of(book));
        BDDMockito.given(driveService.uploadFile(ArgumentMatchers.any(), ArgumentMatchers.eq("book-files"))).willReturn("https://drive/file2");
        BDDMockito.given(bookRepository.save(ArgumentMatchers.any())).willAnswer(inv -> inv.getArgument(0));

        BookRespondDto dto = sut.uploadBookFile(99L,
                new MockMultipartFile("file", "b.pdf", "application/pdf", new byte[5]));

        Assertions.assertThat(dto.status()).isEqualTo("ACTIVE");
    }

    @Test @DisplayName("uploadCoverImage — sets coverImageUrl")
    void uploadCover() throws IOException {
        BDDMockito.given(bookRepository.findById(99L)).willReturn(Optional.of(book));
        BDDMockito.given(driveService.uploadFile(ArgumentMatchers.any(), ArgumentMatchers.eq("book-covers"))).willReturn("https://drive/cover1");
        BDDMockito.given(bookRepository.save(ArgumentMatchers.any())).willAnswer(inv -> inv.getArgument(0));

        BookRespondDto dto = sut.uploadCoverImage(99L,
                new MockMultipartFile("file", "cover.jpg", "image/jpeg", new byte[10]));

        Assertions.assertThat(dto.coverImageUrl()).isEqualTo("https://drive/cover1");
    }

    @Test @DisplayName("uploadBookFile — throws when book not found")
    void uploadFile_bookMissing() {
        BDDMockito.given(bookRepository.findById(999L)).willReturn(Optional.empty());
        Assertions.assertThatThrownBy(() -> sut.uploadBookFile(999L,
                new MockMultipartFile("f", "b.pdf", "application/pdf", new byte[1])))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Book not found");
    }
}

//  BookServiceImplTest

@ExtendWith(MockitoExtension.class)
@DisplayName("BookServiceImpl")
class BookServiceImplTest {

    @Mock BookRepository    bookRepository;
    @Mock AuthorsRepository authorsRepository;
    @InjectMocks BookServiceImpl sut;

    private AuthorsEntity author;
    private BookEntity    book;

    @BeforeEach
    void setUp() {
        author = new AuthorsEntity();
        author.setId(1L); author.setName("Михаил Булгаков"); author.setNickname("bulgakov");

        book = new BookEntity();
        book.setId(10L); book.setTitle("Мастер и Маргарита");
        book.setStatus(BookStatus.ACTIVE); book.setAuthor(author);
        book.setGenres(new HashSet<>(Set.of("Роман")));
    }

    @Test @DisplayName("getAllBooks returns mapped DTOs")
    void getAllBooks() {
        BDDMockito.given(bookRepository.findAllWithAuthor()).willReturn(List.of(book));
        Assertions.assertThat(sut.getAllBooks()).hasSize(1).first().extracting(BookRespondDto::title)
                .isEqualTo("Мастер и Маргарита");
    }

    @Test @DisplayName("getAllBooks returns empty list when no books")
    void getAllBooks_empty() {
        BDDMockito.given(bookRepository.findAllWithAuthor()).willReturn(List.of());
        Assertions.assertThat(sut.getAllBooks()).isEmpty();
    }

    @Test @DisplayName("getBookById throws when not found")
    void getBookById_notFound() {
        BDDMockito.given(bookRepository.findByIdWithAuthor(99L)).willReturn(Optional.empty());
        Assertions.assertThatThrownBy(() -> sut.getBookById(99L)).isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("addNewBook — creates with correct author")
    void addNewBook() {
        BookRequestDto dto = new BookRequestDto(
                "Белая гвардия", new BigDecimal("899"), LocalDate.of(1925, 1, 1),
                null, null, "Описание", "ACTIVE", Set.of("Роман"), 1L);

        BDDMockito.given(authorsRepository.findById(1L)).willReturn(Optional.of(author));
        BDDMockito.given(bookRepository.save(ArgumentMatchers.any())).willAnswer(inv -> { BookEntity b = inv.getArgument(0); b.setId(20L); return b; });

        BookRespondDto result = sut.addNewBook(dto);
        Assertions.assertThat(result.authorName()).isEqualTo("Михаил Булгаков");
        Assertions.assertThat(result.status()).isEqualTo("ACTIVE");
    }

    @Test @DisplayName("addNewBook — defaults to DRAFT when status is null")
    void addNewBook_defaultsDraft() {
        BookRequestDto dto = new BookRequestDto("Тест", null, null, null, null, null, null, null, 1L);
        BDDMockito.given(authorsRepository.findById(1L)).willReturn(Optional.of(author));
        BDDMockito.given(bookRepository.save(ArgumentMatchers.any())).willAnswer(inv -> { BookEntity b = inv.getArgument(0); b.setId(21L); return b; });

        BookRespondDto result = sut.addNewBook(dto);
        Assertions.assertThat(result.status()).isEqualTo("DRAFT");
    }

    @Test @DisplayName("addNewBook — throws when author missing")
    void addNewBook_authorMissing() {
        BookRequestDto dto = new BookRequestDto("T", null, null, null, null, null, null, null, 999L);
        BDDMockito.given(authorsRepository.findById(999L)).willReturn(Optional.empty());
        Assertions.assertThatThrownBy(() -> sut.addNewBook(dto)).isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("editBookInfo — updates non-null fields only")
    void editBookInfo_partialUpdate() {
        BDDMockito.given(bookRepository.findById(10L)).willReturn(Optional.of(book));
        BDDMockito.given(bookRepository.save(ArgumentMatchers.any())).willAnswer(inv -> inv.getArgument(0));

        BookRequestDto patch = new BookRequestDto("Новое название", null, null, null, null, "Описание", null, null, null);
        BookRespondDto result = sut.editBookInfo(10L, patch);
        Assertions.assertThat(result.title()).isEqualTo("Новое название");
    }

    @Test @DisplayName("deleteBookById — archives the book (soft delete)")
    void deleteBookById_archives() {
        BDDMockito.given(bookRepository.findById(10L)).willReturn(Optional.of(book));
        BDDMockito.given(bookRepository.save(ArgumentMatchers.any())).willAnswer(inv -> inv.getArgument(0));

        sut.deleteBookById(10L);

        ArgumentCaptor<BookEntity> captor = ArgumentCaptor.forClass(BookEntity.class);
        BDDMockito.then(bookRepository).should().save(captor.capture());
        Assertions.assertThat(captor.getValue().getStatus()).isEqualTo(BookStatus.ARCHIVED);
    }
}

//  AuthServiceTest

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService")
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @InjectMocks AuthService sut;

    @Test @DisplayName("register — saves user with BCrypt hashed password")
    void register_saves() {
        BDDMockito.given(userRepository.existsByUsername("alice")).willReturn(false);
        BDDMockito.given(userRepository.existsByEmail("alice@test.com")).willReturn(false);
        BDDMockito.given(userRepository.save(ArgumentMatchers.any())).willAnswer(inv -> { UserEntity u = inv.getArgument(0); u.setId(1L); return u; });

        AuthDto.AuthResponse resp = sut.register(
                new AuthDto.RegisterRequest("alice", "alice@test.com", "password123"));

        Assertions.assertThat(resp.token()).isNotBlank();
        Assertions.assertThat(resp.user().username()).isEqualTo("alice");

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        BDDMockito.then(userRepository).should().save(captor.capture());
        Assertions.assertThat(captor.getValue().getPassword()).startsWith("$2a$");
    }

    @Test @DisplayName("register — throws when username taken")
    void register_usernameTaken() {
        BDDMockito.given(userRepository.existsByUsername("alice")).willReturn(true);
        Assertions.assertThatThrownBy(() ->
                sut.register(new AuthDto.RegisterRequest("alice", "a@a.com", "pass123")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("занято");
    }

    @Test @DisplayName("register — throws when email taken")
    void register_emailTaken() {
        BDDMockito.given(userRepository.existsByUsername("bob")).willReturn(false);
        BDDMockito.given(userRepository.existsByEmail("dup@test.com")).willReturn(true);
        Assertions.assertThatThrownBy(() ->
                sut.register(new AuthDto.RegisterRequest("bob", "dup@test.com", "pass123")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email");
    }

    @Test @DisplayName("login — returns token for valid credentials")
    void login_success() {
        String hash = new BCryptPasswordEncoder().encode("password123");
        UserEntity u = new UserEntity("alice", "alice@test.com", hash);
        u.setId(1L);
        BDDMockito.given(userRepository.findByUsername("alice")).willReturn(Optional.of(u));
        BDDMockito.given(userRepository.save(ArgumentMatchers.any())).willReturn(u);

        AuthDto.AuthResponse resp = sut.login(new AuthDto.LoginRequest("alice", "password123"));
        Assertions.assertThat(resp.token()).isNotBlank();
    }

    @Test @DisplayName("login — throws for wrong password")
    void login_wrongPassword() {
        String hash = new BCryptPasswordEncoder().encode("correctPass");
        UserEntity u = new UserEntity("alice", "alice@test.com", hash);
        u.setId(1L);
        BDDMockito.given(userRepository.findByUsername("alice")).willReturn(Optional.of(u));

        Assertions.assertThatThrownBy(() -> sut.login(new AuthDto.LoginRequest("alice", "wrongPass")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Неверный");
    }

    @Test @DisplayName("login — throws for unknown username")
    void login_unknownUser() {
        BDDMockito.given(userRepository.findByUsername("ghost")).willReturn(Optional.empty());
        Assertions.assertThatThrownBy(() -> sut.login(new AuthDto.LoginRequest("ghost", "x")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test @DisplayName("findByToken — delegates to repository")
    void findByToken() {
        UserEntity u = new UserEntity(); u.setId(7L);
        BDDMockito.given(userRepository.findBySessionToken("abc")).willReturn(Optional.of(u));
        assertThat(sut.findByToken("abc")).isPresent()
                .get().extracting(UserEntity::getId).isEqualTo(7L);
    }
}

//  CommentServiceImplTest

@ExtendWith(MockitoExtension.class)
@DisplayName("CommentServiceImpl")
class CommentServiceImplTest {

    @Mock CommentRepository commentRepository;
    @Mock BookRepository    bookRepository;
    @Mock UserRepository    userRepository;
    @InjectMocks CommentServiceImpl sut;

    private UserEntity    user;
    private BookEntity    book;
    private CommentEntity comment;

    @BeforeEach
    void setUp() {
        user = new UserEntity("user1", "u@test.com", "hash"); user.setId(1L);
        book = new BookEntity(); book.setId(10L); book.setTitle("Книга");
        comment = new CommentEntity("Отличная книга!", book, user); comment.setId(100L);
    }

    @Test @DisplayName("addComment — saves and returns DTO")
    void addComment_saves() {
        BDDMockito.given(bookRepository.findById(10L)).willReturn(Optional.of(book));
        BDDMockito.given(userRepository.findById(1L)).willReturn(Optional.of(user));
        BDDMockito.given(commentRepository.save(ArgumentMatchers.any())).willAnswer(inv -> { CommentEntity c = inv.getArgument(0); c.setId(200L); return c; });

        CommentRespondDto result = sut.addComment(
                new CommentRequestDto("Хорошо!", 5, 10L, null), 1L);

        Assertions.assertThat(result.content()).isEqualTo("Хорошо!");
        Assertions.assertThat(result.rating()).isEqualTo(5);
    }

    @Test @DisplayName("deleteComment — throws when user is not the owner")
    void deleteComment_notOwner() {
        BDDMockito.given(commentRepository.findById(100L)).willReturn(Optional.of(comment));
        Assertions.assertThatThrownBy(() -> sut.deleteComment(100L, 99L))
                .isInstanceOf(RuntimeException.class);
    }

    @Test @DisplayName("deleteComment — succeeds for owner")
    void deleteComment_owner() {
        BDDMockito.given(commentRepository.findById(100L)).willReturn(Optional.of(comment));
        Assertions.assertThatCode(() -> sut.deleteComment(100L, 1L)).doesNotThrowAnyException();
        BDDMockito.then(commentRepository).should().delete(comment);
    }

    @Test @DisplayName("getAverageRatingByBookId — returns 0.0 when no ratings")
    void averageRating_empty() {
        BDDMockito.given(commentRepository.findAverageRatingByBookId(10L)).willReturn(Optional.empty());
        Assertions.assertThat(sut.getAverageRatingByBookId(10L)).isEqualTo(0.0);
    }

    @Test @DisplayName("getAverageRatingByBookId — returns correct value")
    void averageRating_value() {
        BDDMockito.given(commentRepository.findAverageRatingByBookId(10L)).willReturn(Optional.of(4.5));
        Assertions.assertThat(sut.getAverageRatingByBookId(10L)).isEqualTo(4.5);
    }

    @Test @DisplayName("isCommentOwner — true for owner, false for other")
    void isOwner() {
        BDDMockito.given(commentRepository.findById(100L)).willReturn(Optional.of(comment));
        Assertions.assertThat(sut.isCommentOwner(100L, 1L)).isTrue();
        Assertions.assertThat(sut.isCommentOwner(100L, 99L)).isFalse();
    }
}
