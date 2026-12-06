package com.angusreader.dto;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** multipart/form-data з ChapterModal.js: number, title, pages[]. */
public record ChapterRequest(Double number, String title, List<MultipartFile> pages) {}
