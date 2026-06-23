package com.example.LibraryApi.service;

import com.example.LibraryApi.web.dto.AuthorRequestDto;
import com.example.LibraryApi.web.dto.AuthorRespondDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface AuthorService { // сервис авторов

    AuthorRespondDto getAuthorById(Long id); //получение автора по id

    List<AuthorRespondDto> getAllAuthors(); // получение списка авторов

    AuthorRespondDto addNewAuthor(AuthorRequestDto author); // новый автор

    AuthorRespondDto updateAuthor(Long id, AuthorRequestDto author); // изменение автора

    void deleteAuthorById(Long id); // удаление автора
}