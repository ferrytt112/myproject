package com.recommend.shop.util;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class IdUtils {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private IdUtils() {
    }

    public static String generateOrderNo() {
        return LocalDateTime.now(ZoneOffset.UTC).format(FORMATTER) + randomDigits(4);
    }

    public static String generatePaymentNo() {
        return LocalDateTime.now(ZoneOffset.UTC).format(FORMATTER) + randomDigits(6);
    }

    private static String randomDigits(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(ThreadLocalRandom.current().nextInt(10));
        }
        return builder.toString();
    }
}
