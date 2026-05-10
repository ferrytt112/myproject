package com.recommend.shop.controller;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.PageResult;
import com.recommend.shop.entity.Item;
import com.recommend.shop.entity.UserBehavior;
import com.recommend.shop.entity.UserFavorite;
import com.recommend.shop.service.BehaviorService;
import com.recommend.shop.service.RecommendationService;
import com.recommend.shop.util.PaginationUtils;
import com.recommend.shop.util.TypeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/behaviors")
@RequiredArgsConstructor
public class BehaviorsController extends BaseController {

    private final BehaviorService behaviorService;
    private final RecommendationService recommendationService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        PageResult<UserBehavior> result = behaviorService.listBehaviors(currentUserId(), page, pageSize);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> payload) {
        requireFields(payload, "behavior_type");
        UserBehavior behavior = behaviorService.logBehavior(currentUserId(), payload);
        return success(behavior);
    }

    @GetMapping("/favorites")
    public Map<String, Object> favorites(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        PageResult<UserFavorite> result = behaviorService.listFavorites(currentUserId(), page, pageSize);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @PostMapping("/favorites")
    public Map<String, Object> toggleFavorite(@RequestBody Map<String, Object> payload) {
        requireFields(payload, "item_id");
        Long itemId = TypeUtils.toLong(payload.get("item_id"));
        BehaviorService.FavoriteToggleResult result = behaviorService.toggleFavorite(currentUserId(), itemId);
        if ("removed".equals(result.state())) {
            return success(null);
        }
        if (result.favorite() == null) {
            throw new BusinessException("favorite_failed");
        }
        return success(result.favorite());
    }

    @GetMapping("/recommendations")
    public Map<String, Object> recommendations(@RequestParam Map<String, String> params) {
        Integer limit = toInt(params.get("limit"));
        int size = limit == null ? 12 : limit;
        List<Item> items = recommendationService.recommendForUser(currentUserId(), size);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("items", items);
        return success(data);
    }
}
