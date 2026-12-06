package com.angusreader.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

/**
 * multipart/form-data, який надсилає ComicModal.js.
 * genres приходить як JSON-рядок, наприклад '["Action","Drama"]'.
 * Для оновлення передані лише ті поля, що не null.
 */
public record ComicRequest(
        @Size(max = 200, message = "Title is too long") String title,
        String description,
        String author,
        String artist,
        String genres,
        @Pattern(regexp = "ongoing|completed|hiatus", message = "Invalid status") String status,
        Integer year,
        String language,
        MultipartFile cover) {}
