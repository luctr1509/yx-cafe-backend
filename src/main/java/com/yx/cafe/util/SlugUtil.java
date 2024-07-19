package com.yx.cafe.util;

import com.github.slugify.Slugify;

public class SlugUtil {
    private static final Slugify slugify = Slugify.builder()
            .lowerCase(true)
            .build();

    public static String generateSlug(String input) {
        return slugify.slugify(input);
    }
}
