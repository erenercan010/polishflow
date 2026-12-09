package com.polishflow.util;

import java.util.Locale;

public final class LikePatterns {

    private LikePatterns() {
    }

    /**
     * Builds a "contains" pattern for SQL LIKE from text typed by a user.
     * In LIKE, % and _ are wildcards, so they are escaped (with a backslash)
     * to be searched for literally. No text at all matches everything.
     */
    public static String contains(String search) {
        if (search == null || search.isBlank()) {
            return "%";
        }
        String escaped = search.trim().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
