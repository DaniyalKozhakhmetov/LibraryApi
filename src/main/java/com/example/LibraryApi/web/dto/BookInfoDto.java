package com.example.LibraryApi.web.dto;

import java.time.LocalDate;

public record BookInfoDto(
        Long id,
        String title,
        java.math.BigDecimal price,
        LocalDate publishDate,
        String coverImageUrl){}