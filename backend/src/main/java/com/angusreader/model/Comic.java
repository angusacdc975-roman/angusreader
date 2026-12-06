package com.angusreader.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "comics")
public class Comic {

    public static final Set<String> STATUSES = Set.of("ongoing", "completed", "hiatus");

    @Id
    private String id;

    private String title;

    @Indexed(unique = true, sparse = true)
    private String titleSlug;

    private String description = "";
    private String cover = "";
    private String author = "";
    private String artist = "";
    private List<String> genres = new ArrayList<>();
    private String status = "ongoing";
    private Integer year;
    private String language = "uk";

    private List<Chapter> chapters = new ArrayList<>();
    private List<Comment> comments = new ArrayList<>();

    private long views = 0;
    private double rating = 0;
    private int ratingCount = 0;

    @Field(targetType = FieldType.OBJECT_ID)
    private String createdBy;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
