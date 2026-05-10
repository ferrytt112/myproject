package com.recommend.shop.controller;

import com.recommend.shop.common.ApiResponses;
import com.recommend.shop.common.BusinessException;
import com.recommend.shop.security.SecurityUtils;
import com.recommend.shop.util.TypeUtils;
import com.recommend.shop.util.ValidationUtils;
import org.springframework.http.HttpStatus;

import java.util.Map;

public abstract class BaseController {

    protected Map<String, Object> success(Object data) {
        return ApiResponses.success(data);
    }

    protected Long currentUserId() {
        Long userId = SecurityUtils.currentUserId();
        if (userId == null) {
            throw new BusinessException("unauthorized", HttpStatus.UNAUTHORIZED);
        }
        return userId;
    }

    protected Integer toInt(String value) {
        return TypeUtils.toInt(value);
    }

    protected Long toLong(String value) {
        return TypeUtils.toLong(value);
    }

    protected void requireFields(Map<String, Object> payload, String... fields) {
        ValidationUtils.requireFields(payload, fields);
    }

    protected void throwError(String message) {
        throw new BusinessException(message);
    }
}
