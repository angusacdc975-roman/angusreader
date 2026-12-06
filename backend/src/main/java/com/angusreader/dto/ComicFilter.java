package com.angusreader.dto;

/** Параметри пошуку/фільтрації каталогу. Порожні рядки означають "без фільтра". */
public record ComicFilter(String search, String genre, String status) {}
