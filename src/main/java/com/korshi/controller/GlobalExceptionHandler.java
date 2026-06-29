package com.korshi.controller;

import com.korshi.exception.AuthenticationException;
import com.korshi.exception.NotFoundException;
import com.korshi.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Centralized handling of business and unexpected exceptions across all
 * controllers, so views always receive a user-friendly message instead of a
 * raw stack trace.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    public String handleNotFound(NotFoundException e, Model model) {
        log.warn("Resource not found: {}", e.getMessage());
        model.addAttribute("message", e.getMessage());
        return "error/404";
    }

    @ExceptionHandler(AuthenticationException.class)
    public String handleAuth(AuthenticationException e, Model model) {
        log.info("Authentication failure: {}", e.getMessage());
        model.addAttribute("error", e.getMessage());
        return "auth/login";
    }

    @ExceptionHandler(ServiceException.class)
    public String handleService(ServiceException e, Model model) {
        log.warn("Business rule violation: {}", e.getMessage());
        model.addAttribute("message", e.getMessage());
        return "error/business";
    }

    @ExceptionHandler(Exception.class)
    public String handleUnexpected(Exception e, Model model) {
        log.error("Unexpected error", e);
        model.addAttribute("message", "An unexpected error occurred. Please try again later.");
        return "error/500";
    }
}
