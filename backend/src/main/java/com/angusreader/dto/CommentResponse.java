package com.angusreader.dto;

import com.angusreader.model.Comment;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record CommentResponse(
        @JsonProperty("_id") String id,
        String user,
        String username,
        String text,
        Instant createdAt) {

    public static CommentResponse from(Comment c) {
        return new CommentResponse(c.getId(), c.getUser(), c.getUsername(), c.getText(), c.getCreatedAt());
    }
}
