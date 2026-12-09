package com.example.blog.dto;

import java.time.LocalDateTime;

public record CommentResponseDTO(
        Long id,
        Long postId,
        String authorName,
        String content,
        LocalDateTime createdAt) {

}
