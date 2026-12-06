package com.angusreader.dto;

import com.angusreader.model.User;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/**
 * Публічне представлення користувача (без пароля).
 * Віддає і "id" (як /login у Node), і "_id" (як /me у Node), щоб фронтенд працював без змін.
 */
public record UserResponse(
        String id,
        String username,
        String email,
        String role,
        String avatar,
        List<String> bookmarks,
        Instant createdAt) {

    @JsonProperty("_id")
    public String legacyId() {
        return id;
    }

    public static UserResponse from(User u) {
        return new UserResponse(
                u.getId(), u.getUsername(), u.getEmail(), u.getRole(), u.getAvatar(),
                u.getBookmarks().stream().map(Object::toString).toList(),
                u.getCreatedAt());
    }
}
