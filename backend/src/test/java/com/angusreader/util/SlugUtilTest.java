package com.angusreader.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SlugUtilTest {

    @Test
    void slugifiesLatinAndCyrillic() {
        assertEquals("spider-man-new-day", SlugUtil.slugify("Spider-Man: New Day!"));
        assertEquals("людина-павук", SlugUtil.slugify("Людина-Павук"));
    }

    @Test
    void trimsAndCollapsesDashes() {
        assertEquals("a-b", SlugUtil.slugify("  a   b  "));
    }
}
