package com.flashsale.system.categories.component;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class SlugUtils {
    private static final Pattern NON_LATIN   = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE  = Pattern.compile("[\\s]+");
    private static final Pattern MULTI_DASH  = Pattern.compile("-{2,}");

    private SlugUtils() {}

    /**
     * "iPhone 15 Pro Max" → "iphone-15-pro-max"
     */
    public static String toSlug(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        return NON_LATIN.matcher(
                        MULTI_DASH.matcher(
                                NON_LATIN.matcher(
                                        WHITESPACE.matcher(normalized.toLowerCase(Locale.ROOT))
                                                .replaceAll("-")
                                ).replaceAll("")
                        ).replaceAll("-")
                ).replaceAll("")
                .replaceAll("^-|-$", "");  // trim dashes ở đầu/cuối
    }

    /**
     * Nếu slug đã tồn tại → thêm số vào sau: "iphone-15" → "iphone-15-2"
     */
    public static String uniqueSlug(String base, java.util.function.Predicate<String> existsFn) {
        String candidate = toSlug(base);
        int suffix = 2;
        while (existsFn.test(candidate)) {
            candidate = toSlug(base) + "-" + suffix++;
        }
        return candidate;
    }
}
