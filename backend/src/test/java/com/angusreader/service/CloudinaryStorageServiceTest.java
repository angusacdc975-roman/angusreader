package com.angusreader.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CloudinaryStorageServiceTest {

    @Test
    void extractsPublicIdWithVersion() {
        String url = "https://res.cloudinary.com/demo/image/upload/v1718000000/angusreader_covers/abc123.jpg";
        assertEquals("angusreader_covers/abc123", CloudinaryStorageService.extractPublicId(url));
    }

    @Test
    void extractsPublicIdWithoutVersion() {
        String url = "https://res.cloudinary.com/demo/image/upload/angusreader_covers/a.b.webp";
        assertEquals("angusreader_covers/a.b", CloudinaryStorageService.extractPublicId(url));
    }

    @Test
    void returnsNullForForeignUrls() {
        assertNull(CloudinaryStorageService.extractPublicId("https://example.com/image.jpg"));
        assertNull(CloudinaryStorageService.extractPublicId(null));
    }
}
