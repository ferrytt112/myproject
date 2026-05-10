package com.recommend.shop.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.Map;

@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final Map<String, Object> extra;

    public BusinessException(String message) {
        this(message, HttpStatus.BAD_REQUEST, Collections.emptyMap());
    }

    public BusinessException(String message, HttpStatus status) {
        this(message, status, Collections.emptyMap());
    }

    public BusinessException(String message, HttpStatus status, Map<String, Object> extra) {
        super(message);
        this.status = status;
        this.extra = extra == null ? Collections.emptyMap() : extra;
    }
}
