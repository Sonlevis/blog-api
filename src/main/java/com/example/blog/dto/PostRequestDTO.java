package com.example.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostRequestDTO(
        @NotBlank(message = "Tiêu đề không được để trống") @Size(max = 200, message = "Tiêu đề tối đa 200 kí tự") String title,
        @NotBlank(message = "Nội dung không được để trống") String content) {

}
