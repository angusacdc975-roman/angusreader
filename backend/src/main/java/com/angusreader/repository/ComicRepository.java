package com.angusreader.repository;

import com.angusreader.model.Comic;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Базові CRUD-операції дає MongoRepository,
 * а складні запити (пошук + пагінація, проєкції, атомарні оновлення) — ComicRepositoryCustom.
 */
public interface ComicRepository extends MongoRepository<Comic, String>, ComicRepositoryCustom {

    boolean existsByTitleSlug(String titleSlug);
}
