package com.example.LibraryApi.web.controllers;

import com.example.LibraryApi.service.AuthorService;
import com.example.LibraryApi.web.dto.AuthorRequestDto;
import com.example.LibraryApi.web.dto.AuthorRespondDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService service;

    public AuthorController(AuthorService service){
        this.service = service;
    }

    @GetMapping("/{id}")
    public AuthorRespondDto getAuthorById(@PathVariable Long id){
        return service.getAuthorById(id);
    }

    @GetMapping
    public List<AuthorRespondDto> getAllAuthors(){
        return service.getAllAuthors();
    }

    @PostMapping
    public AuthorRespondDto addNewAuthor(@RequestBody AuthorRequestDto author){
        return service.addNewAuthor(author);
    }

    @PutMapping("/{id}")
    public AuthorRespondDto updateAuthor(@PathVariable Long id, @RequestBody AuthorRequestDto author){
        return service.updateAuthor(id, author);
    }

    @DeleteMapping("/{id}")
    public void deleteAuthor(@PathVariable Long id){
        service.deleteAuthorById(id);
    }
}