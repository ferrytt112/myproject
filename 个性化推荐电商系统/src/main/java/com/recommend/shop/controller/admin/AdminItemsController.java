package com.recommend.shop.controller.admin;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.PageResult;
import com.recommend.shop.controller.BaseController;
import com.recommend.shop.entity.Item;
import com.recommend.shop.entity.ItemImage;
import com.recommend.shop.entity.ItemSpec;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/items")
@RequiredArgsConstructor
public class AdminItemsController extends BaseController {

    private final ItemService itemService;
    private final AdminLogService adminLogService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        String keyword = params.get("keyword");
        Long categoryId = toLong(params.get("category_id"));
        Integer status = toInt(params.get("status"));
        PageResult<Item> result = itemService.listItems(
            page,
            pageSize,
            keyword,
            categoryId,
            status,
            null,
            null,
            null,
            false
        );
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        requireFields(payload, "category_id", "name");
        Item item = itemService.createItem(payload);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "item",
            "add",
            item.getId(),
            "item",
            "create item " + item.getName(),
            request,
            null
        );
        return success(item);
    }

    @GetMapping("/{itemId}")
    public Map<String, Object> detail(@PathVariable Long itemId) {
        Item item = itemService.getItemById(itemId, true);
        if (item == null) {
            throw new BusinessException("item_not_found");
        }
        return success(item);
    }

    @PutMapping("/{itemId}")
    public Map<String, Object> update(
        @PathVariable Long itemId,
        @RequestBody Map<String, Object> payload,
        HttpServletRequest request
    ) {
        Item item = itemService.getItemById(itemId, true);
        if (item == null) {
            throw new BusinessException("item_not_found");
        }
        Item updated = itemService.updateItem(item, payload);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "item",
            "update",
            item.getId(),
            "item",
            "update item " + item.getName(),
            request,
            null
        );
        return success(updated);
    }

    @DeleteMapping("/{itemId}")
    public Map<String, Object> delete(@PathVariable Long itemId, HttpServletRequest request) {
        Item item = itemService.getItemById(itemId, true);
        if (item == null) {
            throw new BusinessException("item_not_found");
        }
        Item deleted = itemService.deleteItem(item);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "item",
            "delete",
            item.getId(),
            "item",
            "delete item " + item.getName(),
            request,
            null
        );
        return success(deleted);
    }

    @GetMapping("/{itemId}/images")
    public Map<String, Object> images(@PathVariable Long itemId, @RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        List<ItemImage> images = itemService.listItemImages(itemId);
        int total = images.size();
        int start = Math.max(0, (page - 1) * pageSize);
        int end = Math.min(total, start + pageSize);
        List<ItemImage> sliced = start >= end ? List.of() : images.subList(start, end);
        return success(PaginationUtils.buildPagination(page, pageSize, total, sliced));
    }

    @PostMapping("/{itemId}/images")
    public Map<String, Object> addImage(
        @PathVariable Long itemId,
        @RequestBody Map<String, Object> payload,
        HttpServletRequest request
    ) {
        requireFields(payload, "image_url");
        ItemImage image = itemService.createItemImage(itemId, payload);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "item",
            "add",
            image.getId(),
            "item_image",
            "create item image",
            request,
            null
        );
        return success(image);
    }

    @PutMapping("/images/{imageId}")
    public Map<String, Object> updateImage(
        @PathVariable Long imageId,
        @RequestBody Map<String, Object> payload,
        HttpServletRequest request
    ) {
        requireFields(payload, "image_url");
        ItemImage image = itemService.getItemImageById(imageId);
        if (image == null) {
            throw new BusinessException("image_not_found");
        }
        ItemImage updated = itemService.updateItemImage(image, payload);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "item",
            "update",
            image.getId(),
            "item_image",
            "update item image",
            request,
            null
        );
        return success(updated);
    }

    @DeleteMapping("/images/{imageId}")
    public Map<String, Object> deleteImage(@PathVariable Long imageId, HttpServletRequest request) {
        ItemImage image = itemService.getItemImageById(imageId);
        if (image == null) {
            throw new BusinessException("image_not_found");
        }
        itemService.deleteItemImage(image);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "item",
            "delete",
            imageId,
            "item_image",
            "delete item image",
            request,
            null
        );
        return success(image);
    }

    @GetMapping("/{itemId}/specs")
    public Map<String, Object> specs(@PathVariable Long itemId, @RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        List<ItemSpec> specs = itemService.listItemSpecs(itemId);
        int total = specs.size();
        int start = Math.max(0, (page - 1) * pageSize);
        int end = Math.min(total, start + pageSize);
        List<ItemSpec> sliced = start >= end ? List.of() : specs.subList(start, end);
        return success(PaginationUtils.buildPagination(page, pageSize, total, sliced));
    }

    @PostMapping("/{itemId}/specs")
    public Map<String, Object> addSpec(
        @PathVariable Long itemId,
        @RequestBody Map<String, Object> payload,
        HttpServletRequest request
    ) {
        requireFields(payload, "spec_name", "spec_value");
        ItemSpec spec = itemService.createItemSpec(itemId, payload);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "item",
            "add",
            spec.getId(),
            "item_spec",
            "create item spec",
            request,
            null
        );
        return success(spec);
    }

    @PutMapping("/specs/{specId}")
    public Map<String, Object> updateSpec(
        @PathVariable Long specId,
        @RequestBody Map<String, Object> payload,
        HttpServletRequest request
    ) {
        requireFields(payload, "spec_name", "spec_value");
        ItemSpec spec = itemService.getItemSpecById(specId);
        if (spec == null) {
            throw new BusinessException("spec_not_found");
        }
        ItemSpec updated = itemService.updateItemSpec(spec, payload);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "item",
            "update",
            spec.getId(),
            "item_spec",
            "update item spec",
            request,
            null
        );
        return success(updated);
    }

    @DeleteMapping("/specs/{specId}")
    public Map<String, Object> deleteSpec(@PathVariable Long specId, HttpServletRequest request) {
        ItemSpec spec = itemService.getItemSpecById(specId);
        if (spec == null) {
            throw new BusinessException("spec_not_found");
        }
        itemService.deleteItemSpec(spec);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "item",
            "delete",
            specId,
            "item_spec",
            "delete item spec",
            request,
            null
        );
        return success(spec);
    }
}
