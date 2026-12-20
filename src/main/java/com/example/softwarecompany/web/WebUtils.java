package com.example.softwarecompany.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.validation.BindingResult;

public final class WebUtils {
    private WebUtils() {
    }

    public static String backUrl(HttpServletRequest request, String fallback) {
        String referer = request.getHeader("Referer");
        return referer == null || referer.isBlank() ? fallback : referer;
    }

    public static String firstError(BindingResult result) {
        return result.getAllErrors().isEmpty() ? "Invalid input"
                : result.getAllErrors().getFirst().getDefaultMessage();
    }
}
