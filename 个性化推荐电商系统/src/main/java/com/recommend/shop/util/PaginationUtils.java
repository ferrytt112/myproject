package com.recommend.shop.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PaginationUtils {

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    private PaginationUtils() {
    }

    public static int parsePage(String pageRaw) {
        Integer parsed = TypeUtils.toInt(pageRaw);
        if (parsed == null || parsed < 1) {
            return DEFAULT_PAGE;
        }
        return parsed;
    }

    public static int parsePageSize(String sizeRaw) {
        Integer parsed = TypeUtils.toInt(sizeRaw);
        if (parsed == null || parsed < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(parsed, MAX_PAGE_SIZE);
    }

    public static Map<String, Object> buildPagination(int page, int pageSize, long total, List<?> items) {
        long totalPages = pageSize <= 0 ? 0 : (total + pageSize - 1) / pageSize;
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("page", page);
        data.put("page_size", pageSize);
        data.put("total", total);
        data.put("total_pages", totalPages);
        data.put("items", items);
        return data;
    }
}
