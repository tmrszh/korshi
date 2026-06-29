package com.korshi.util;

/**
 * HTML-encodes free-text user input before it is rendered back, to mitigate
 * stored XSS via item descriptions, review comments, etc.
 */
public final class InputSanitizer {

    private InputSanitizer() { }

    public static String escapeHtml(String input) {
        if (input == null) {
            return null;
        }
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }
}
