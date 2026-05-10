package com.recommend.shop.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ApiResponses {

    private ApiResponses() {
    }

    public static Map<String, Object> success(Object data) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("code", 0);
        payload.put("message", "ok");
        payload.put("data", data);
        return payload;
    }

    public static ResponseEntity<Map<String, Object>> error(String message) {
        return error(message, HttpStatus.BAD_REQUEST, null);
    }

    public static ResponseEntity<Map<String, Object>> error(String message, HttpStatus status) {
        return error(message, status, null);
    }

    public static ResponseEntity<Map<String, Object>> error(
        String message,
        HttpStatus status,
        Map<String, Object> extra
    ) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("code", 1);
        payload.put("message", message == null ? "error" : message);
        payload.put("data", null);
        if (extra != null && !extra.isEmpty()) {
            payload.putAll(extra);
        }
        return ResponseEntity.status(status).body(payload);
    }
}
