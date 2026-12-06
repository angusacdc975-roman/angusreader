package com.angusreader.dto;

import com.angusreader.model.Chapter;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

public record ChapterResponse(
        @JsonProperty("_id") String id,
        Double number,
        String title,
        List<String> pages,
        Instant publishedAt,
        long views) {

    public static ChapterResponse from(Chapter c) {
        return new ChapterResponse(c.getId(), c.getNumber(), c.getTitle(),
                c.getPages(), c.getPublishedAt(), c.getViews());
    }
}
