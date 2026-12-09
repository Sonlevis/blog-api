package com.example.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequestDTO(
        @NotBlank(message = "Tên hiển thị không được để trống") @Size(max = 100, message = "Tên hiển thị tối đa 100 ký tự") String authorName,

        @NotBlank(message = "Nội dung không được để trống") @Size(max = 1000, message = "Nội dung tối đa 1000 ký tự") String content) {

}
