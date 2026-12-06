package com.angusreader.dto;

import com.angusreader.model.Comic;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

public record ComicResponse(
        @JsonProperty("_id") String id,
        String title,
        String titleSlug,
        String description,
        String cover,
        String author,
        String artist,
        List<String> genres,
        String status,
        Integer year,
        String language,
        List<ChapterResponse> chapters,
        List<CommentResponse> comments,
        long views,
        double rating,
        int ratingCount,
        String createdBy,
        Instant createdAt,
        Instant updatedAt) {

    public static ComicResponse from(Comic c) {
        return new ComicResponse(
                c.getId(), c.getTitle(), c.getTitleSlug(), c.getDescription(), c.getCover(),
                c.getAuthor(), c.getArtist(), c.getGenres(), c.getStatus(), c.getYear(), c.getLanguage(),
                c.getChapters().stream().map(ChapterResponse::from).toList(),
                c.getComments().stream().map(CommentResponse::from).toList(),
                c.getViews(), c.getRating(), c.getRatingCount(),
                c.getCreatedBy(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
