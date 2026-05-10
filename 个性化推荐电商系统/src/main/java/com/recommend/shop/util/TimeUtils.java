package com.recommend.shop.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class TimeUtils {

    private TimeUtils() {
    }

    public static LocalDateTime utcNow() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }

    public static LocalDate utcToday() {
        return LocalDate.now(ZoneOffset.UTC);
    }
}
