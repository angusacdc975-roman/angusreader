package com.angusreader.service;

import com.angusreader.config.AppProperties;
import com.angusreader.exception.ApiException;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class CloudinaryStorageService implements FileStorageService {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    /** .../upload/v123456/angusreader_covers/filename.jpg  ->  angusreader_covers/filename */
    private static final Pattern PUBLIC_ID = Pattern.compile("/upload/(?:v\\d+/)?(.+)\\.[^./]+$");

    private final Cloudinary cloudinary;
    private final String folder;

    public CloudinaryStorageService(Cloudinary cloudinary, AppProperties props) {
        this.cloudinary = cloudinary;
        this.folder = props.cloudinary().folder();
    }

    @Override
    public String upload(MultipartFile file) {
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw ApiException.badRequest("Дозволені формати зображень: jpeg, png, jpg, webp");
        }
        try {
            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "folder", folder,
                    "resource_type", "image"));
            return (String) result.get("secure_url");
        } catch (IOException e) {
            log.error("Cloudinary upload failed", e);
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Помилка Cloudinary: " + e.getMessage());
        }
    }

    @Override
    public List<String> uploadAll(Collection<MultipartFile> files) {
        return files.stream().map(this::upload).toList();
    }

    @Override
    public void deleteByUrls(Collection<String> urls) {
        List<String> publicIds = urls.stream()
                .map(CloudinaryStorageService::extractPublicId)
                .filter(Objects::nonNull)
                .toList();
        if (publicIds.isEmpty()) return;

        // Cloudinary приймає до 100 public_id за один запит
        for (int i = 0; i < publicIds.size(); i += 100) {
            List<String> batch = publicIds.subList(i, Math.min(i + 100, publicIds.size()));
            try {
                cloudinary.api().deleteResources(batch, ObjectUtils.emptyMap());
                log.info("Очищено з Cloudinary: {}", batch);
            } catch (Exception e) {
                log.warn("Не вдалося видалити файли з Cloudinary: {}", e.getMessage());
            }
        }
    }

    static String extractPublicId(String url) {
        if (url == null) return null;
        Matcher m = PUBLIC_ID.matcher(url);
        return m.find() ? m.group(1) : null;
    }
}
