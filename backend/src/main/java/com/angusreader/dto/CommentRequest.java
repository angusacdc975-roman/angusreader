package com.angusreader.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** username з тіла запиту ігнорується — береться з токена (захист від підробки). */
public record CommentRequest(
        @NotBlank(message = "Text is required")
        @Size(max = 2000, message = "Comment is too long") String text,
        String username) {}
