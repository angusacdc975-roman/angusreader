package com.angusreader.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Вбудований документ (embedded) усередині Comic.chapters. */
@Getter
@Setter
@NoArgsConstructor
public class Chapter {

    @Field(name = "_id", targetType = FieldType.OBJECT_ID)
    private String id = new ObjectId().toHexString();

    private Double number;
    private String title = "";
    private List<String> pages = new ArrayList<>();
    private Instant publishedAt = Instant.now();
    private long views = 0;
}
