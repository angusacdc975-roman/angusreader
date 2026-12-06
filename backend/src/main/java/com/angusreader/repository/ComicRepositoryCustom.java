package com.angusreader.repository;

import com.angusreader.dto.ComicFilter;
import com.angusreader.model.Comment;
import com.angusreader.model.Comic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

public interface ComicRepositoryCustom {

    /** Пошук/фільтрація з пагінацією. Сторінки розділів (chapters.pages) та коментарі не завантажуються. */
    Page<Comic> search(ComicFilter filter, Pageable pageable);

    /** Перші N коміксів у заданому порядку (для /popular та /latest), без pages/comments. */
    List<Comic> findTop(Sort sort, int limit);

    List<String> findAllGenres();

    /** Комікс без chapters.pages (легка версія для сторінки коміксу). */
    Optional<Comic> findSummaryById(String id);

    Optional<Comic> findSummaryByTitleSlug(String slug);

    /** Атомарні оновлення ($inc / $set / $push / $pull) — без перезапису всього документа. */
    boolean incrementViews(String comicId);

    boolean incrementChapterViews(String comicId, double chapterNumber);

    void updateRating(String comicId, double rating, int ratingCount);

    boolean pushComment(String comicId, Comment comment);

    boolean pullComment(String comicId, String commentId);
}
