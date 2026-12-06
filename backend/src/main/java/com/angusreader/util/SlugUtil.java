package com.angusreader.util;

import java.util.Locale;

public final class SlugUtil {

    private SlugUtil() {}

    /** Той самий алгоритм, що й у Mongoose pre('save'). */
    public static String slugify(String title) {
        return title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9а-яіїєё]", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
