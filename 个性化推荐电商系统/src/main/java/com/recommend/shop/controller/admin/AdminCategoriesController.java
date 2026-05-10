package com.recommend.shop.controller.admin;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.PageResult;
import com.recommend.shop.controller.BaseController;
import com.recommend.shop.entity.Category;
import com.recommend.shop.service.AdminLogService;
import com.recommend.shop.service.ItemService;
import com.recommend.shop.util.PaginationUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoriesController extends BaseController {

    private final ItemService itemService;
    private final AdminLogService adminLogService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        String keyword = params.get("keyword");
        Integer status = toInt(params.get("status"));
        PageResult<Category> result = itemService.listCategories(page, pageSize, keyword, status, false);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        requireFields(payload, "name");
        Category category = itemService.createCategory(payload);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "category",
            "add",
            category.getId(),
            "category",
            "create category " + category.getName(),
            request,
            null
        );
        return success(category);
    }

    @PutMapping("/{categoryId}")
    public Map<String, Object> update(
        @PathVariable Long categoryId,
        @RequestBody Map<String, Object> payload,
        HttpServletRequest request
    ) {
        Category category = itemService.getCategoryById(categoryId, false);
        if (category == null) {
            throw new BusinessException("category_not_found");
        }
        Category updated = itemService.updateCategory(category, payload);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "category",
            "update",
            category.getId(),
            "category",
            "update category " + category.getName(),
            request,
            null
        );
        return success(updated);
    }

    @DeleteMapping("/{categoryId}")
    public Map<String, Object> delete(@PathVariable Long categoryId, HttpServletRequest request) {
        Category category = itemService.getCategoryById(categoryId, false);
        if (category == null) {
            throw new BusinessException("category_not_found");
        }
        Category deleted = itemService.deleteCategory(category);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "category",
            "delete",
            category.getId(),
            "category",
            "delete category " + category.getName(),
            request,
            null
        );
        return success(deleted);
    }
}
