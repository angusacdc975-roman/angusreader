package com.angusreader.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.time.Instant;

/** Вбудований документ (embedded) усередині Comic.comments. */
@Getter
@Setter
@NoArgsConstructor
public class Comment {

    @Field(name = "_id", targetType = FieldType.OBJECT_ID)
    private String id = new ObjectId().toHexString();

    @Field(targetType = FieldType.OBJECT_ID)
    private String user;

    private String username;
    private String text;
    private Instant createdAt = Instant.now();
}
