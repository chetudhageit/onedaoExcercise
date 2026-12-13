package com.onedao.exercise.config;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;

/** Writes security errors in the same JSON shape as GlobalExceptionHandler. */
final class JsonErrorWriter {
    private JsonErrorWriter() {}

    static void write(HttpServletResponse res, int status, String error, String message, String path) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.getWriter().write("{\"timestamp\":\"" + Instant.now() + "\",\"status\":" + status
                + ",\"error\":\"" + esc(error) + "\",\"message\":\"" + esc(message) + "\",\"path\":\"" + esc(path) + "\"}");
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
