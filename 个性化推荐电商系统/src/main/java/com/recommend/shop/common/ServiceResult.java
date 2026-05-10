package com.recommend.shop.common;

public record ServiceResult<T>(T data, String error) {

    public static <T> ServiceResult<T> ok(T data) {
        return new ServiceResult<>(data, null);
    }

    public static <T> ServiceResult<T> fail(String error) {
        return new ServiceResult<>(null, error);
    }

    public boolean isSuccess() {
        return error == null;
    }
}
