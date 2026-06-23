package com.example.LibraryApi.service.impl;

import com.example.LibraryApi.entity.AuthorsEntity;
import com.example.LibraryApi.entity.BookEntity;
import com.example.LibraryApi.entity.enums.BookStatus;
import com.example.LibraryApi.repository.AuthorsRepository;
import com.example.LibraryApi.repository.BookRepository;
import com.example.LibraryApi.service.GoogleDriveService;
import com.example.LibraryApi.web.dto.BookRespondDto;
import com.example.LibraryApi.web.dto.InteractionDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashSet;

/**
 * Handles:
 *   1. Creating an empty DRAFT book (status = DRAFT, no file required)
 *   2. Uploading / replacing the book content file (PDF/EPUB), which promotes DRAFT to ACTIVE
 *   3. Uploading / replacing the cover image
 */
@Service
@Transactional
public class BookDraftService {

    private static final Logger log = LoggerFactory.getLogger(BookDraftService.class);

    private final BookRepository     bookRepository;
    private final AuthorsRepository  authorsRepository;
    private final GoogleDriveService driveService;

    public BookDraftService(BookRepository bookRepository,
                             AuthorsRepository authorsRepository,
                             GoogleDriveService driveService) {
        this.bookRepository    = bookRepository;
        this.authorsRepository = authorsRepository;
        this.driveService      = driveService;
    }

    /**
     * Creates an empty book in DRAFT status.
     * The author can later fill in details and upload a file.
     */
    public BookRespondDto createEmptyDraft(InteractionDto.CreateDraftRequest request) {
        AuthorsEntity author = authorsRepository.findById(request.authorId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Author not found: " + request.authorId()));

        String title = (request.title() != null && !request.title().isBlank())
                ? request.title().trim()
                : "Новая книга";

        BookEntity draft = new BookEntity();
        draft.setTitle(title);
        draft.setDescription("");
        draft.setStatus(BookStatus.DRAFT);
        draft.setPublished(false);
        draft.setAuthor(author);
        draft.setLastModifiedDate(LocalDate.now());
        draft.setGenres(new HashSet<>());

        BookEntity saved = bookRepository.save(draft);
        log.info("Empty draft created: id={} title='{}' authorId={}", saved.getId(), title, request.authorId());
        return BookRespondDto.fromEntity(saved);
    }

    /**
     * Uploads a book content file (PDF/EPUB) from device storage to Google Drive
     * and links it to the book.  DRAFT books are auto-promoted to ACTIVE.
     */
    public BookRespondDto uploadBookFile(Long bookId, MultipartFile file) throws IOException {
        BookEntity book = requireBook(bookId);

        // Delete old file from Drive if present
        if (book.getFileUrl() != null) {
            deleteFromDriveSilently(book.getFileUrl());
        }

        String fileUrl = driveService.uploadFile(file, "book-files");
        book.setFileUrl(fileUrl);
        book.setLastModifiedDate(LocalDate.now());

        // Promote DRAFT to ACTIVE once a file is attached
        if (book.getStatus() == BookStatus.DRAFT) {
            book.publish();
        }

        BookEntity saved = bookRepository.save(book);
        log.info("Book file uploaded for bookId={}: {}", bookId, fileUrl);
        return BookRespondDto.fromEntity(saved);
    }

    /**
     * Uploads / replaces the cover image for the given book.
     */
    public BookRespondDto uploadCoverImage(Long bookId, MultipartFile file) throws IOException {
        BookEntity book = requireBook(bookId);

        if (book.getCoverImageUrl() != null) {
            deleteFromDriveSilently(book.getCoverImageUrl());
        }

        String coverUrl = driveService.uploadFile(file, "book-covers");
        book.setCoverImageUrl(coverUrl);
        book.setLastModifiedDate(LocalDate.now());

        BookEntity saved = bookRepository.save(book);
        log.info("Cover uploaded for bookId={}: {}", bookId, coverUrl);
        return BookRespondDto.fromEntity(saved);
    }

    // Helpers
    private BookEntity requireBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + id));
    }

    /**
     * Extracts Google Drive file ID from a share/download URL and attempts deletion.
     * Failures are logged as warnings (don't break the upload flow).
     */
    private void deleteFromDriveSilently(String url) {
        try {
            String fileId = extractDriveFileId(url);
            if (fileId != null) driveService.deleteFile(fileId);
        } catch (Exception e) {
            log.warn("Could not delete old Drive file (url={}): {}", url, e.getMessage());
        }
    }

    /**
     * Parses ?id=FILE_ID from a Google Drive content link.
     * https://drive.google.com/uc?id=FILE_ID&export=download
     */
    private String extractDriveFileId(String url) {
        if (url == null || !url.contains("id=")) return null;
        int start = url.indexOf("id=") + 3;
        int end   = url.indexOf("&", start);
        return end > start ? url.substring(start, end) : url.substring(start);
    }
}
