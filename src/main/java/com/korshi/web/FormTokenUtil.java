package com.korshi.web;

import jakarta.servlet.http.HttpSession;

import java.util.UUID;

/**
 * Generates and validates one-time tokens to protect against duplicate form
 * submissions (e.g. pressing F5 after a POST, or double-clicking submit).
 */
public final class FormTokenUtil {

    private FormTokenUtil() { }

    public static String generate(HttpSession session) {
        String token = UUID.randomUUID().toString();
        session.setAttribute(SessionKeys.FORM_TOKEN, token);
        return token;
    }

    /** Validates and immediately invalidates the token so it cannot be reused. */
    public static boolean isValid(HttpSession session, String submittedToken) {
        Object expected = session.getAttribute(SessionKeys.FORM_TOKEN);
        session.removeAttribute(SessionKeys.FORM_TOKEN);
        return expected != null && expected.equals(submittedToken);
    }
}
