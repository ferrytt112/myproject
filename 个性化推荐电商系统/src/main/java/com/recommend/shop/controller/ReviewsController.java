package com.recommend.shop.controller;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.PageResult;
import com.recommend.shop.common.ServiceResult;
import com.recommend.shop.entity.Review;
import com.recommend.shop.service.ReviewService;
import com.recommend.shop.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewsController extends BaseController {

    private final ReviewService reviewService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        PageResult<Review> result = reviewService.listReviews(page, pageSize, null, currentUserId(), null);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> payload) {
        requireFields(payload, "order_item_id", "content");
        ServiceResult<Review> result = reviewService.createReview(currentUserId(), payload);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        return success(result.data());
    }
}
