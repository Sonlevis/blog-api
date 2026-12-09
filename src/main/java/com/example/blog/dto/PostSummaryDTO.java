package com.example.blog.dto;

import java.time.LocalDateTime;

public record PostSummaryDTO(
                Long id,
                String title,
                String excerpt,
                String authorName,
                LocalDateTime createdAt) {

}
