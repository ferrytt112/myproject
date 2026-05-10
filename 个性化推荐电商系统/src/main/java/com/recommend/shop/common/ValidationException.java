package com.recommend.shop.common;

import org.springframework.http.HttpStatus;

import java.util.LinkedHashMap;
import java.util.Map;

public class ValidationException extends BusinessException {

    public ValidationException(Map<String, Object> errors) {
        super("Input payload validation failed", HttpStatus.BAD_REQUEST, wrap(errors));
    }

    private static Map<String, Object> wrap(Map<String, Object> errors) {
        Map<String, Object> extra = new LinkedHashMap<>();
        extra.put("errors", errors == null ? new LinkedHashMap<>() : errors);
        return extra;
    }
}
