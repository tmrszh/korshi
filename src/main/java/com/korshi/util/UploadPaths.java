package com.korshi.util;

/**
 * Resolves the upload directory identically for both the root application
 * context ({@code AppConfig}, where files are written) and the servlet
 * context ({@code WebConfig}, where they are served as static resources) —
 * computed once in plain Java to avoid relying on Spring's property
 * placeholder resolution behaving identically across two separate contexts.
 */
public final class UploadPaths {

    private UploadPaths() { }

    public static String resolveUploadDir() {
        return System.getProperty("user.home") + "/korshi-uploads";
    }
}
