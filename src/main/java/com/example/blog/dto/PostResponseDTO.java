package com.example.blog.dto;

import java.time.LocalDateTime;

public record PostResponseDTO(
                Long id,
                String title,
                String content,
                String authorUsername,
                LocalDateTime createdAt,
                LocalDateTime updatedAt) {

}
