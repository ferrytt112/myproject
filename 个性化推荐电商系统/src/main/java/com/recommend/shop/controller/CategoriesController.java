package com.recommend.shop.controller;

import com.recommend.shop.entity.Category;
import com.recommend.shop.service.ItemService;
import com.recommend.shop.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoriesController extends BaseController {

    private final ItemService itemService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        String tree = params.get("tree");
        if ("1".equals(tree) || "true".equals(tree) || "True".equals(tree)) {
            List<Map<String, Object>> treeItems = itemService.getCategoryTree();
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("page", 1);
            data.put("page_size", treeItems.size());
            data.put("total", treeItems.size());
            data.put("total_pages", 1);
            data.put("items", treeItems);
            return success(data);
        }
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        List<Category> categories = itemService.getActiveCategories();
        int total = categories.size();
        int start = Math.max(0, (page - 1) * pageSize);
        int end = Math.min(total, start + pageSize);
        List<Category> sliced = start >= end ? List.of() : categories.subList(start, end);
        return success(PaginationUtils.buildPagination(page, pageSize, total, sliced));
    }
}
