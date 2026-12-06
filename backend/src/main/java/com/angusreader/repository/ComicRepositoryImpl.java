package com.angusreader.repository;

import com.angusreader.dto.ComicFilter;
import com.angusreader.model.Comic;
import com.angusreader.model.Comment;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Реалізація кастомних запитів (Spring Data підхоплює клас за суфіксом "Impl"). */
@RequiredArgsConstructor
public class ComicRepositoryImpl implements ComicRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public Page<Comic> search(ComicFilter filter, Pageable pageable) {
        Query query = buildFilterQuery(filter);

        long total = mongo.count(query, Comic.class);

        query.with(pageable);
        excludeHeavyFields(query);
        List<Comic> content = mongo.find(query, Comic.class);

        return new PageImpl<>(content, pageable, total);
    }

    @Override
    public List<Comic> findTop(Sort sort, int limit) {
        Query query = new Query().with(sort).limit(limit);
        excludeHeavyFields(query);
        return mongo.find(query, Comic.class);
    }

    @Override
    public List<String> findAllGenres() {
        return mongo.findDistinct(new Query(), "genres", Comic.class, String.class).stream()
                .filter(StringUtils::hasText)
                .sorted()
                .toList();
    }

    @Override
    public Optional<Comic> findSummaryById(String id) {
        Query query = Query.query(Criteria.where("id").is(id));
        query.fields().exclude("chapters.pages");
        return Optional.ofNullable(mongo.findOne(query, Comic.class));
    }

    @Override
    public Optional<Comic> findSummaryByTitleSlug(String slug) {
        Query query = Query.query(Criteria.where("titleSlug").is(slug));
        query.fields().exclude("chapters.pages");
        return Optional.ofNullable(mongo.findOne(query, Comic.class));
    }

    @Override
    public boolean incrementViews(String comicId) {
        return mongo.updateFirst(
                Query.query(Criteria.where("id").is(comicId)),
                new Update().inc("views", 1),
                Comic.class).getMatchedCount() > 0;
    }

    @Override
    public boolean incrementChapterViews(String comicId, double chapterNumber) {
        Query query = Query.query(Criteria.where("id").is(comicId)
                .and("chapters").elemMatch(Criteria.where("number").is(chapterNumber)));
        return mongo.updateFirst(query, new Update().inc("chapters.$.views", 1), Comic.class)
                .getMatchedCount() > 0;
    }

    @Override
    public void updateRating(String comicId, double rating, int ratingCount) {
        mongo.updateFirst(
                Query.query(Criteria.where("id").is(comicId)),
                new Update().set("rating", rating).set("ratingCount", ratingCount),
                Comic.class);
    }

    @Override
    public boolean pushComment(String comicId, Comment comment) {
        return mongo.updateFirst(
                Query.query(Criteria.where("id").is(comicId)),
                new Update().push("comments", comment),
                Comic.class).getMatchedCount() > 0;
    }

    @Override
    public boolean pullComment(String comicId, String commentId) {
        return mongo.updateFirst(
                Query.query(Criteria.where("id").is(comicId)),
                new Update().pull("comments", new Document("_id", new ObjectId(commentId))),
                Comic.class).getModifiedCount() > 0;
    }

    // ---------------------------------------------------------------- helpers

    private static Query buildFilterQuery(ComicFilter filter) {
        Query query = new Query();
        if (filter == null) return query;

        List<Criteria> and = new ArrayList<>();

        if (StringUtils.hasText(filter.search())) {
            // Pattern.quote — користувацький ввід не трактується як регулярний вираз (захист від ReDoS/injection)
            Pattern p = Pattern.compile(Pattern.quote(filter.search().trim()),
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            and.add(new Criteria().orOperator(
                    Criteria.where("title").regex(p),
                    Criteria.where("description").regex(p),
                    Criteria.where("author").regex(p),
                    Criteria.where("genres").regex(p)));
        }
        if (StringUtils.hasText(filter.genre())) {
            and.add(Criteria.where("genres").is(filter.genre()));
        }
        if (StringUtils.hasText(filter.status())) {
            and.add(Criteria.where("status").is(filter.status()));
        }

        if (!and.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(and.toArray(new Criteria[0])));
        }
        return query;
    }

    private static void excludeHeavyFields(Query query) {
        query.fields().exclude("chapters.pages").exclude("comments");
    }
}
