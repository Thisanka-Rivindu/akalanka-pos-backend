package lk.acpt.akalanka_hotel_pos_backend.util;

import org.springframework.util.StringUtils;

public final class TextUtil {

    private TextUtil() {
    }

    /** Trims the value; returns null when it is null or blank (used for optional search filters). */
    public static String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
