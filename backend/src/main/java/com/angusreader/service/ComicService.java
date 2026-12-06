package com.angusreader.service;

import com.angusreader.config.AppProperties;
import com.angusreader.dto.*;
import com.angusreader.exception.ApiException;
import com.angusreader.model.Chapter;
import com.angusreader.model.Comic;
import com.angusreader.model.Comment;
import com.angusreader.model.User;
import com.angusreader.repository.ComicRepository;
import com.angusreader.util.IdUtil;
import com.angusreader.util.SlugUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ComicService {

    /** Поля, за якими дозволено сортувати каталог (захист від довільних імен полів у ?sort=). */
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("title", "createdAt", "updatedAt", "views", "rating", "ratingCount", "year");

    private final ComicRepository comicRepository;
    private final FileStorageService storage;
    private final ObjectMapper objectMapper;
    private final AppProperties props;

    // ================================================================ READ

    /** Каталог: пошук + фільтри + сортування + пагінація. */
    public ComicPageResponse getComics(ComicFilter filter, String sort, Integer page, Integer limit) {
        Pageable pageable = buildPageable(sort, page, limit);
        Page<Comic> result = comicRepository.search(filter, pageable);
        return ComicPageResponse.from(result);
    }

    public List<ComicResponse> getPopular() {
        return comicRepository.findTop(Sort.by(Sort.Direction.DESC, "views"), 10)
                .stream().map(ComicResponse::from).toList();
    }

    public List<ComicResponse> getLatest() {
        return comicRepository.findTop(Sort.by(Sort.Direction.DESC, "updatedAt"), 20)
                .stream().map(ComicResponse::from).toList();
    }

    public List<String> getGenres() {
        return comicRepository.findAllGenres();
    }

    /** Комікс за ObjectId або slug. Збільшує лічильник переглядів. */
    public ComicResponse getComic(String idOrSlug) {
        Comic comic = null;
        if (IdUtil.isObjectId(idOrSlug)) {
            comic = comicRepository.findSummaryById(idOrSlug).orElse(null);
        }
        if (comic == null) {
            comic = comicRepository.findSummaryByTitleSlug(idOrSlug)
                    .orElseThrow(() -> ApiException.notFound("Comic not found"));
        }
        comicRepository.incrementViews(comic.getId());
        comic.setViews(comic.getViews() + 1);
        return ComicResponse.from(comic);
    }

    public ChapterResponse getChapter(String comicId, double chapterNumber) {
        Comic comic = findComicOrThrow(comicId);
        Chapter chapter = comic.getChapters().stream()
                .filter(c -> c.getNumber() != null && c.getNumber() == chapterNumber)
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("Chapter not found"));

        comicRepository.incrementChapterViews(comicId, chapterNumber);
        chapter.setViews(chapter.getViews() + 1);
        return ChapterResponse.from(chapter);
    }

    // ================================================================ COMICS (admin)

    public ComicResponse createComic(ComicRequest req, User admin) {
        if (!StringUtils.hasText(req.title())) {
            throw ApiException.badRequest("Title is required");
        }

        Comic comic = new Comic();
        comic.setTitle(req.title().trim());
        comic.setTitleSlug(uniqueSlug(comic.getTitle()));
        comic.setCreatedBy(admin.getId());
        applyComicFields(comic, req);

        if (req.cover() != null && !req.cover().isEmpty()) {
            comic.setCover(storage.upload(req.cover()));
        }
        return ComicResponse.from(comicRepository.save(comic));
    }

    public ComicResponse updateComic(String id, ComicRequest req) {
        Comic comic = findComicOrThrow(id);

        if (req.title() != null) {
            if (!StringUtils.hasText(req.title())) throw ApiException.badRequest("Title is required");
            comic.setTitle(req.title().trim()); // slug не змінюється — як і в Node-версії
        }
        applyComicFields(comic, req);

        if (req.cover() != null && !req.cover().isEmpty()) {
            String oldCover = comic.getCover();
            comic.setCover(storage.upload(req.cover()));
            if (StringUtils.hasText(oldCover)) storage.deleteByUrls(List.of(oldCover));
        }
        return ComicResponse.from(comicRepository.save(comic));
    }

    /** Видаляє комікс разом з обкладинкою та всіма сторінками розділів у хмарі. */
    public void deleteComic(String id) {
        Comic comic = findComicOrThrow(id);

        List<String> urls = new ArrayList<>();
        if (StringUtils.hasText(comic.getCover())) urls.add(comic.getCover());
        comic.getChapters().forEach(ch -> urls.addAll(ch.getPages()));
        storage.deleteByUrls(urls);

        comicRepository.delete(comic);
    }

    // ================================================================ CHAPTERS (admin)

    public ComicResponse addChapter(String comicId, ChapterRequest req) {
        if (req.number() == null) throw ApiException.badRequest("Chapter number is required");
        Comic comic = findComicOrThrow(comicId);

        Chapter chapter = new Chapter();
        chapter.setNumber(req.number());
        chapter.setTitle(req.title() != null ? req.title() : "");
        chapter.setPages(storage.uploadAll(nonEmpty(req.pages())));

        comic.getChapters().add(chapter);
        sortChapters(comic);
        return ComicResponse.from(comicRepository.save(comic));
    }

    public ComicResponse updateChapter(String comicId, String chapterId, ChapterRequest req) {
        Comic comic = findComicOrThrow(comicId);
        Chapter chapter = findChapterOrThrow(comic, chapterId);

        if (req.number() != null) chapter.setNumber(req.number());
        if (req.title() != null) chapter.setTitle(req.title());

        List<MultipartFile> newPages = nonEmpty(req.pages());
        if (!newPages.isEmpty()) {
            List<String> uploaded = storage.uploadAll(newPages);
            storage.deleteByUrls(chapter.getPages()); // старі сторінки видаляємо після успішного завантаження нових
            chapter.setPages(uploaded);
        }

        sortChapters(comic);
        return ComicResponse.from(comicRepository.save(comic));
    }

    public ComicResponse deleteChapter(String comicId, String chapterId) {
        Comic comic = findComicOrThrow(comicId);
        Chapter chapter = findChapterOrThrow(comic, chapterId);

        storage.deleteByUrls(chapter.getPages());
        comic.getChapters().remove(chapter);
        return ComicResponse.from(comicRepository.save(comic));
    }

    // ================================================================ RATING / COMMENTS

    public RatingResponse rate(String comicId, int rating) {
        Comic comic = findComicOrThrow(comicId);
        int count = comic.getRatingCount();
        double newRating = ((comic.getRating() * count) + rating) / (count + 1);

        comicRepository.updateRating(comicId, newRating, count + 1);
        return new RatingResponse(newRating, count + 1);
    }

    public List<CommentResponse> addComment(String comicId, CommentRequest req, User author) {
        if (!comicRepository.existsById(comicId)) {
            throw ApiException.notFound("Comic not found");
        }
        Comment comment = new Comment();
        comment.setUser(author.getId());
        comment.setUsername(author.getUsername());
        comment.setText(req.text().trim());

        comicRepository.pushComment(comicId, comment);

        // повертаємо оновлений список, як у Express-версії
        return findComicOrThrow(comicId).getComments().stream().map(CommentResponse::from).toList();
    }

    public void deleteComment(String comicId, String commentId, User requester) {
        Comic comic = comicRepository.findById(comicId)
                .orElseThrow(() -> ApiException.notFound("Комікс не знайдено"));

        Comment comment = comic.getComments().stream()
                .filter(c -> c.getId().equals(commentId))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("Коментар не знайдено"));

        boolean isAuthor = comment.getUser() != null && comment.getUser().equals(requester.getId());
        if (!isAuthor && !requester.isAdmin()) {
            throw ApiException.forbidden("Ви не можете видалити чужий коментар");
        }
        comicRepository.pullComment(comicId, commentId);
    }

    // ================================================================ helpers

    private Pageable buildPageable(String sort, Integer page, Integer limit) {
        int pageIndex = Math.max(1, page != null ? page : 1) - 1; // API нумерує з 1, Spring — з 0
        int size = limit != null ? limit : props.pagination().defaultLimit();
        size = Math.min(Math.max(1, size), props.pagination().maxLimit());
        return PageRequest.of(pageIndex, size, parseSort(sort));
    }

    /** "-views" -> views DESC, "title" -> title ASC. Невідомі поля замінюються на -createdAt. */
    private Sort parseSort(String sort) {
        if (!StringUtils.hasText(sort)) return Sort.by(Sort.Direction.DESC, "createdAt");

        boolean desc = sort.startsWith("-");
        String field = desc ? sort.substring(1) : sort;
        if (!SORTABLE_FIELDS.contains(field)) return Sort.by(Sort.Direction.DESC, "createdAt");

        // другий ключ робить порядок стабільним між сторінками
        return Sort.by(desc ? Sort.Direction.DESC : Sort.Direction.ASC, field)
                .and(Sort.by(Sort.Direction.ASC, "id"));
    }

    private void applyComicFields(Comic comic, ComicRequest req) {
        if (req.description() != null) comic.setDescription(req.description());
        if (req.author() != null) comic.setAuthor(req.author());
        if (req.artist() != null) comic.setArtist(req.artist());
        if (req.status() != null) comic.setStatus(req.status());
        if (req.year() != null) comic.setYear(req.year());
        if (req.language() != null) comic.setLanguage(req.language());
        if (req.genres() != null) comic.setGenres(parseGenres(req.genres()));
    }

    private List<String> parseGenres(String json) {
        if (!StringUtils.hasText(json)) return new ArrayList<>();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            throw ApiException.badRequest("Invalid genres format, expected JSON array");
        }
    }

    private String uniqueSlug(String title) {
        String base = SlugUtil.slugify(title);
        if (base.isEmpty()) base = "comic";
        String slug = base;
        for (int i = 2; comicRepository.existsByTitleSlug(slug); i++) {
            slug = base + "-" + i;
        }
        return slug;
    }

    private Comic findComicOrThrow(String id) {
        if (!IdUtil.isObjectId(id)) throw ApiException.notFound("Comic not found");
        return comicRepository.findById(id).orElseThrow(() -> ApiException.notFound("Comic not found"));
    }

    private Chapter findChapterOrThrow(Comic comic, String chapterId) {
        return comic.getChapters().stream()
                .filter(c -> c.getId().equals(chapterId))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("Chapter not found"));
    }

    private void sortChapters(Comic comic) {
        comic.getChapters().sort(Comparator.comparing(Chapter::getNumber,
                Comparator.nullsLast(Comparator.naturalOrder())));
    }

    private static List<MultipartFile> nonEmpty(List<MultipartFile> files) {
        if (files == null) return List.of();
        return files.stream().filter(f -> f != null && !f.isEmpty()).toList();
    }
}
