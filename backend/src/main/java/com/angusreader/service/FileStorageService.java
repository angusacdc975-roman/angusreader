package com.angusreader.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;

/** Абстракція над хмарним сховищем зображень (зараз — Cloudinary). */
public interface FileStorageService {

    /** @return публічний URL завантаженого файлу */
    String upload(MultipartFile file);

    /** Завантажує файли послідовно, зберігаючи порядок (важливо для сторінок розділу). */
    List<String> uploadAll(Collection<MultipartFile> files);

    /** Видаляє файли за їхніми URL. Помилки сховища не повинні ламати основну операцію. */
    void deleteByUrls(Collection<String> urls);
}
