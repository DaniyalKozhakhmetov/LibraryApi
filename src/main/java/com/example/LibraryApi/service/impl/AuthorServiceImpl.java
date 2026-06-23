package com.example.LibraryApi.service.impl;

import com.example.LibraryApi.repository.AuthorsRepository;
import com.example.LibraryApi.entity.AuthorsEntity;
import com.example.LibraryApi.service.AuthorService;
import com.example.LibraryApi.web.dto.AuthorRequestDto;
import com.example.LibraryApi.web.dto.AuthorRespondDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class AuthorServiceImpl implements AuthorService {

    private final AuthorsRepository repository;
    private static final Logger log = LoggerFactory.getLogger(AuthorServiceImpl.class);

    public AuthorServiceImpl(AuthorsRepository repository){
        this.repository = repository;
    }

    @Override
    public AuthorRespondDto getAuthorById(Long id) {
        log.info("Author id = {} has been called", id);
        AuthorsEntity entity = repository.findByIdWithBooks(id)
                .orElseThrow(() -> new RuntimeException("Author not found"));
        return AuthorRespondDto.fromEntity(entity);
    }

    @Override
    public List<AuthorRespondDto> getAllAuthors() {
        log.info("All authors list has been called");
        List<AuthorsEntity> entities = repository.findAllWithBooks();
        return entities.stream()
                .map(AuthorRespondDto::fromEntity)
                .toList();
    }

    @Override
    public AuthorRespondDto addNewAuthor(AuthorRequestDto author) {
        log.info("New author has been created");

        // Создаем автора без указания regDate - она установится автоматически
        AuthorsEntity entity = new AuthorsEntity();
        entity.setNickname(author.nickname());
        entity.setName(author.name());
        entity.setAvatarUrl(author.avatarUrl());
        entity.setDescription(author.description());
        entity.setLastSignIn(LocalDate.now());

        AuthorsEntity savedEntity = repository.save(entity);
        return AuthorRespondDto.fromEntity(savedEntity);
    }

    @Override
    public AuthorRespondDto updateAuthor(Long id, AuthorRequestDto author) {
        AuthorsEntity entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found"));
        log.info("Author id = {} has been updated", id);
        entity.setNickname(author.nickname());
        entity.setName(author.name());
        entity.setAvatarUrl(author.avatarUrl());
        entity.setDescription(author.description());

        AuthorsEntity savedEntity = repository.save(entity);
        return AuthorRespondDto.fromEntity(savedEntity);
    }

    @Override
    public void deleteAuthorById(Long id) {
        repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found"));
        log.info("Author id = {} has been deleted", id);
        repository.deleteById(id);
    }
}