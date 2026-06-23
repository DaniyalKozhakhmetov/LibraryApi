package com.example.LibraryApi.web.controllers;

import com.example.LibraryApi.service.impl.BookDraftService;
import com.example.LibraryApi.web.dto.BookRespondDto;
import com.example.LibraryApi.web.dto.InteractionDto;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Endpoints for author book management:
 *
 *   POST /api/books/draft                 — create empty DRAFT (no file required)
 *   POST /api/books/{id}/file  (multipart) — upload / replace book file (PDF/EPUB)
 *   POST /api/books/{id}/cover (multipart) — upload / replace cover image
 *
 * Note: these endpoints live alongside the existing BookController.
 * Spring resolves path precedence: /draft before /{id}.
 */
@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookDraftController {

    private final BookDraftService draftService;

    public BookDraftController(BookDraftService draftService) {
        this.draftService = draftService;
    }

    /**
     * Author taps "New book" to create an empty shell in DRAFT status.
     * Returns the new book DTO including its id, which is needed for subsequent uploads.
     */
    @PostMapping("/draft")
    public ResponseEntity<?> createDraft(
            @Valid @RequestBody InteractionDto.CreateDraftRequest request) {
        try {
            BookRespondDto dto = draftService.createEmptyDraft(request);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Upload or replace the book content file (PDF, EPUB, etc.).
     * Automatically promotes the book from DRAFT to ACTIVE on first upload.
     */
    @PostMapping(value = "/{id}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadBookFile(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("File must not be empty");
        }
        try {
            BookRespondDto dto = draftService.uploadBookFile(id, file);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Upload failed: " + e.getMessage());
        }
    }

    /**
     * Upload or replace the cover image for any book.
     */
    @PostMapping(value = "/{id}/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadCover(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("File must not be empty");
        }
        try {
            BookRespondDto dto = draftService.uploadCoverImage(id, file);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Upload failed: " + e.getMessage());
        }
    }
}
