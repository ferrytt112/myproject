package com.recommend.shop.util;

import com.recommend.shop.common.ValidationException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static void requireFields(Map<String, Object> payload, String... fields) {
        Map<String, Object> errors = new LinkedHashMap<>();
        if (payload == null) {
            for (String field : fields) {
                errors.put(field, "Missing required parameter in the JSON body");
            }
            throwIfErrors(errors);
            return;
        }
        for (String field : fields) {
            Object value = payload.get(field);
            if (value == null) {
                errors.put(field, "Missing required parameter in the JSON body");
                continue;
            }
            if (value instanceof String text && text.trim().isEmpty()) {
                errors.put(field, "Missing required parameter in the JSON body");
            }
            if (value instanceof List<?> list && list.isEmpty()) {
                errors.put(field, "Missing required parameter in the JSON body");
            }
        }
        throwIfErrors(errors);
    }

    public static void requireCondition(boolean condition, String field) {
        if (condition) {
            return;
        }
        Map<String, Object> errors = new LinkedHashMap<>();
        errors.put(field, "Invalid parameter");
        throw new ValidationException(errors);
    }

    public static void throwIfErrors(Map<String, Object> errors) {
        if (errors == null || errors.isEmpty()) {
            return;
        }
        throw new ValidationException(errors);
    }
}
