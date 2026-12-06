package com.angusreader.dto;

import com.angusreader.model.Comic;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Відповідь з пагінацією. Формат збігається з Express-версією:
 * { comics, total, page, pages } — page нумерується з 1.
 */
public record ComicPageResponse(List<ComicResponse> comics, long total, int page, int pages) {

    public static ComicPageResponse from(Page<Comic> p) {
        return new ComicPageResponse(
                p.getContent().stream().map(ComicResponse::from).toList(),
                p.getTotalElements(),
                p.getNumber() + 1,
                p.getTotalPages());
    }
}
