package com.angusreader.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "users")
public class User {

    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";

    @Id
    private String id;

    @Indexed(unique = true)
    private String username;

    @Indexed(unique = true)
    private String email;

    /** BCrypt-хеш (формат сумісний з bcryptjs). */
    private String password;

    private String role = ROLE_USER;

    private String avatar = "";

    /** ObjectId коміксів — так само, як у Mongoose-схемі. */
    private List<ObjectId> bookmarks = new ArrayList<>();

    private List<ReadingHistoryEntry> readingHistory = new ArrayList<>();

    @CreatedDate
    private Instant createdAt;

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class ReadingHistoryEntry {
        private ObjectId comic;
        private Double lastChapter;
        private Instant updatedAt = Instant.now();
    }
}
