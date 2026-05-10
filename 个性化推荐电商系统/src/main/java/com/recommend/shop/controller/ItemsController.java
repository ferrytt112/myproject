package com.recommend.shop.controller;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.PageResult;
import com.recommend.shop.entity.Item;
import com.recommend.shop.entity.ItemImage;
import com.recommend.shop.entity.ItemSpec;
import com.recommend.shop.entity.Review;
import com.recommend.shop.service.ItemService;
import com.recommend.shop.service.ReviewService;
import com.recommend.shop.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemsController extends BaseController {

    private final ItemService itemService;
    private final ReviewService reviewService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        String keyword = params.get("keyword");
        Long categoryId = toLong(params.get("category_id"));
        Integer isHot = toInt(params.get("is_hot"));
        Integer isNew = toInt(params.get("is_new"));
        Integer isRecommend = toInt(params.get("is_recommend"));
        PageResult<Item> result = itemService.listItems(
            page,
            pageSize,
            keyword,
            categoryId,
            1,
            isHot,
            isNew,
            isRecommend,
            false
        );
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @GetMapping("/{itemId}")
    public Map<String, Object> detail(@PathVariable Long itemId) {
        Item item = itemService.getItemById(itemId, false);
        if (item == null || item.getStatus() == null || item.getStatus() != 1) {
            throw new BusinessException("item_not_found");
        }
        List<ItemImage> images = itemService.listItemImages(itemId);
        List<ItemSpec> specs = itemService.listItemSpecs(itemId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("item", item);
        data.put("images", images);
        data.put("specs", specs);
        return success(data);
    }

    @PostMapping("/{itemId}/view")
    public Map<String, Object> increaseView(@PathVariable Long itemId) {
        Item item = itemService.incrementItemView(itemId);
        if (item == null) {
            throw new BusinessException("item_not_found");
        }
        return success(item);
    }

    @GetMapping("/{itemId}/images")
    public Map<String, Object> images(@PathVariable Long itemId) {
        List<ItemImage> images = itemService.listItemImages(itemId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("page", 1);
        data.put("page_size", images.size());
        data.put("total", images.size());
        data.put("total_pages", 1);
        data.put("items", images);
        return success(data);
    }

    @GetMapping("/{itemId}/specs")
    public Map<String, Object> specs(@PathVariable Long itemId) {
        List<ItemSpec> specs = itemService.listItemSpecs(itemId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("page", 1);
        data.put("page_size", specs.size());
        data.put("total", specs.size());
        data.put("total_pages", 1);
        data.put("items", specs);
        return success(data);
    }

    @GetMapping("/{itemId}/reviews")
    public Map<String, Object> reviews(@PathVariable Long itemId, @RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        PageResult<Review> result = reviewService.listReviews(page, pageSize, itemId, null, 1);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }
}
