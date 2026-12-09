package com.example.blog.dto;

public record AuthResponseDTO(
        String token,
        String username,
        String role) {

}
