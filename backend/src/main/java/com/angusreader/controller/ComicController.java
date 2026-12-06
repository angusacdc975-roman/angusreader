package com.angusreader.controller;

import com.angusreader.dto.*;
import com.angusreader.model.User;
import com.angusreader.service.ComicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Тонкий шар: приймає HTTP-запит, делегує {@link ComicService}, формує відповідь.
 * GET-маршрути публічні (див. SecurityConfig), решта вимагає токен; адмінські — роль ADMIN.
 */
@RestController
@RequestMapping("/api/comics")
@RequiredArgsConstructor
public class ComicController {

    private final ComicService comicService;

    // ------------------------------------------------------------ публічні

    /** GET /api/comics?search=&genre=&status=&sort=-createdAt&page=1&limit=20 */
    @GetMapping
    public ComicPageResponse list(@RequestParam(required = false) String search,
                                  @RequestParam(required = false) String genre,
                                  @RequestParam(required = false) String status,
                                  @RequestParam(defaultValue = "-createdAt") String sort,
                                  @RequestParam(required = false) Integer page,
                                  @RequestParam(required = false) Integer limit) {
        return comicService.getComics(new ComicFilter(search, genre, status), sort, page, limit);
    }

    @GetMapping("/popular")
    public List<ComicResponse> popular() {
        return comicService.getPopular();
    }

    @GetMapping("/latest")
    public List<ComicResponse> latest() {
        return comicService.getLatest();
    }

    @GetMapping("/genres")
    public List<String> genres() {
        return comicService.getGenres();
    }

    /** {id} — ObjectId або slug */
    @GetMapping("/{id}")
    public ComicResponse get(@PathVariable String id) {
        return comicService.getComic(id);
    }

    @GetMapping("/{id}/chapter/{chapterNum}")
    public ChapterResponse chapter(@PathVariable String id, @PathVariable double chapterNum) {
        return comicService.getChapter(id, chapterNum);
    }

    // ------------------------------------------------------------ адмін: комікси

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ComicResponse create(@Valid @ModelAttribute ComicRequest request,
                                @AuthenticationPrincipal User admin) {
        return comicService.createComic(request, admin);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ComicResponse update(@PathVariable String id, @Valid @ModelAttribute ComicRequest request) {
        return comicService.updateComic(id, request);
    }

    /** У Node-версії цього маршруту не було, хоча фронтенд його викликає (Catalog, Admin, ComicDetail). */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MessageResponse delete(@PathVariable String id) {
        comicService.deleteComic(id);
        return new MessageResponse("Comic deleted");
    }

    // ------------------------------------------------------------ адмін: розділи

    @PostMapping(value = "/{id}/chapters", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ComicResponse addChapter(@PathVariable String id, @ModelAttribute ChapterRequest request) {
        return comicService.addChapter(id, request);
    }

    @PutMapping(value = "/{id}/chapters/{chapterId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ComicResponse updateChapter(@PathVariable String id, @PathVariable String chapterId,
                                       @ModelAttribute ChapterRequest request) {
        return comicService.updateChapter(id, chapterId, request);
    }

    @DeleteMapping("/{id}/chapters/{chapterId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ComicResponse deleteChapter(@PathVariable String id, @PathVariable String chapterId) {
        return comicService.deleteChapter(id, chapterId);
    }

    // ------------------------------------------------------------ авторизовані користувачі

    @PostMapping("/{id}/rate")
    public RatingResponse rate(@PathVariable String id, @Valid @RequestBody RatingRequest request) {
        return comicService.rate(id, request.rating());
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public List<CommentResponse> addComment(@PathVariable String id,
                                            @Valid @RequestBody CommentRequest request,
                                            @AuthenticationPrincipal User user) {
        return comicService.addComment(id, request, user);
    }

    @DeleteMapping("/{id}/comments/{commentId}")
    public MessageResponse deleteComment(@PathVariable String id, @PathVariable String commentId,
                                         @AuthenticationPrincipal User user) {
        comicService.deleteComment(id, commentId, user);
        return new MessageResponse("Коментар успішно видалено");
    }
}
