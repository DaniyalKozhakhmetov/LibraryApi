package com.example.LibraryApi.service.impl;

import com.example.LibraryApi.entity.AuthorsEntity;
import com.example.LibraryApi.entity.BookEntity;
import com.example.LibraryApi.entity.enums.BookStatus;
import com.example.LibraryApi.repository.AuthorsRepository;
import com.example.LibraryApi.repository.BookRepository;
import com.example.LibraryApi.service.BookService;
import com.example.LibraryApi.web.dto.BookRequestDto;
import com.example.LibraryApi.web.dto.BookRespondDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AuthorsRepository authorsRepository;
    private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);

    public BookServiceImpl(BookRepository bookRepository, AuthorsRepository authorsRepository) {
        this.bookRepository = bookRepository;
        this.authorsRepository = authorsRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public BookRespondDto getBookById(Long id) {
        log.info("Fetching book with id = {}", id);
        BookEntity entity = bookRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
        entity.incrementViewCount();
        bookRepository.save(entity);
        return BookRespondDto.fromEntity(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookRespondDto> getAllBooks() {
        log.info("Fetching all books");
        return bookRepository.findAllWithAuthor()
                .stream()
                .map(BookRespondDto::fromEntity)
                .toList();
    }

    @Override
    public BookRespondDto addNewBook(BookRequestDto dto) {
        log.info("Creating new book: {}", dto.title());

        AuthorsEntity author = authorsRepository.findById(dto.authorId())
                .orElseThrow(() -> new RuntimeException("Author not found with id: " + dto.authorId()));

        BookEntity entity = BookEntity.builder()
                .title(dto.title())
                .description(dto.description())
                .price(dto.price())
                .publishDate(dto.publishDate())
                .lastModifiedDate(LocalDate.now())
                .coverImageUrl(dto.coverImageUrl())
                .fileUrl(dto.fileUrl())
                .status(dto.status() != null ? BookStatus.valueOf(dto.status()) : BookStatus.DRAFT)
                .genres(dto.genres() != null ? dto.genres() : java.util.Set.of())
                .author(author)
                .published(false)
                .build();

        BookEntity saved = bookRepository.save(entity);
        log.info("Book created with id = {}", saved.getId());
        return BookRespondDto.fromEntity(saved);
    }

    @Override
    public BookRespondDto editBookInfo(Long id, BookRequestDto dto) {
        log.info("Updating book with id = {}", id);

        BookEntity entity = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        if (dto.title() != null) entity.setTitle(dto.title());
        if (dto.description() != null) entity.setDescription(dto.description());
        if (dto.price() != null) entity.setPrice(dto.price());
        if (dto.publishDate() != null) entity.setPublishDate(dto.publishDate());
        if (dto.coverImageUrl() != null) entity.setCoverImageUrl(dto.coverImageUrl());
        if (dto.fileUrl() != null) entity.setFileUrl(dto.fileUrl());
        if (dto.genres() != null) entity.setGenres(dto.genres());
        if (dto.status() != null) entity.setStatus(BookStatus.valueOf(dto.status()));
        entity.setLastModifiedDate(LocalDate.now());

        if (dto.authorId() != null) {
            AuthorsEntity author = authorsRepository.findById(dto.authorId())
                    .orElseThrow(() -> new RuntimeException("Author not found"));
            entity.setAuthor(author);
        }

        BookEntity saved = bookRepository.save(entity);
        log.info("Book updated with id = {}", saved.getId());
        return BookRespondDto.fromEntity(saved);
    }

    @Override
    public void deleteBookById(Long id) {
        log.info("Deleting book with id = {}", id);
        BookEntity entity = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
        entity.archive();
        bookRepository.save(entity);
    }
}
