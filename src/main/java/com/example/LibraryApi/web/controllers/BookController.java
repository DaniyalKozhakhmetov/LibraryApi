package com.example.LibraryApi.web.controllers;

import com.example.LibraryApi.service.BookService;
import com.example.LibraryApi.service.GoogleDriveService;
import com.example.LibraryApi.web.dto.BookRequestDto;
import com.example.LibraryApi.web.dto.BookRespondDto;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService service;
    private final GoogleDriveService googleDriveService;

    public BookController(BookService service, GoogleDriveService googleDriveService){
        this.service = service;
        this.googleDriveService = googleDriveService;
    }

    @GetMapping("/{id}")
    public BookRespondDto getBookById(@PathVariable Long id){
        return service.getBookById(id);
    }

    @GetMapping
    public List<BookRespondDto> getAllBooks(){
        return service.getAllBooks();
    }

    @PostMapping
    public ResponseEntity<?> addNewBook(@Valid @RequestBody BookRequestDto book){
        try {
            BookRespondDto result = service.addNewBook(book);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBook(@PathVariable Long id, @Valid @RequestBody BookRequestDto book){
        try {
            BookRespondDto result = service.editBookInfo(id, book);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable Long id){
        service.deleteBookById(id);
    }

    @PostMapping(value = "/with-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addNewBookWithFile(
            @RequestParam("title") String title,
            @RequestParam(value = "price", required = false) BigDecimal price,
            @RequestParam(value = "publishDate", required = false) LocalDate publishDate,
            @RequestParam("authorId") Long authorId,
            @RequestParam(value = "coverImage", required = false) MultipartFile coverImage,
            @RequestParam(value = "bookFile", required = false) MultipartFile bookFile,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "genres", required = false) List<String> genres) {

        try {
            String coverImageUrl = null;
            String fileUrl = null;

            if (coverImage != null && !coverImage.isEmpty()) {
                coverImageUrl = googleDriveService.uploadFile(coverImage, "book-covers");
            }

            if (bookFile != null && !bookFile.isEmpty()) {
                fileUrl = googleDriveService.uploadFile(bookFile, "book-files");
            }

            BookRequestDto bookRequest = new BookRequestDto(
                    title,
                    price,
                    publishDate,
                    coverImageUrl,
                    fileUrl,
                    description,
                    "ACTIVE", // status
                    genres != null ? java.util.Set.copyOf(genres) : java.util.Set.of(),
                    authorId
            );

            BookRespondDto result = service.addNewBook(bookRequest);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}