package com.recommend.shop.controller.admin;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.PageResult;
import com.recommend.shop.controller.BaseController;
import com.recommend.shop.entity.Review;
import com.recommend.shop.service.AdminLogService;
import com.recommend.shop.service.ReviewService;
import com.recommend.shop.util.PaginationUtils;
import com.recommend.shop.util.TypeUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/reviews")
@RequiredArgsConstructor
public class AdminReviewsController extends BaseController {

    private final ReviewService reviewService;
    private final AdminLogService adminLogService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        Long itemId = toLong(params.get("item_id"));
        Integer status = toInt(params.get("status"));
        PageResult<Review> result = reviewService.listReviews(page, pageSize, itemId, null, status);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @PatchMapping("/{reviewId}/status")
    public Map<String, Object> updateStatus(
        @PathVariable Long reviewId,
        @RequestBody Map<String, Object> payload,
        HttpServletRequest request
    ) {
        requireFields(payload, "status");
        Review review = reviewService.getReviewById(reviewId);
        if (review == null) {
            throw new BusinessException("review_not_found");
        }
        Integer status = TypeUtils.toInt(payload.get("status"));
        Review updated = reviewService.updateReviewStatus(review, status);
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "review",
            "status",
            review.getId(),
            "review",
            "update review status",
            request,
            null
        );
        return success(updated);
    }

    @PostMapping("/{reviewId}/reply")
    public Map<String, Object> reply(
        @PathVariable Long reviewId,
        @RequestBody Map<String, Object> payload,
        HttpServletRequest request
    ) {
        requireFields(payload, "reply_content");
        Review review = reviewService.getReviewById(reviewId);
        if (review == null) {
            throw new BusinessException("review_not_found");
        }
        Review updated = reviewService.replyReview(review, TypeUtils.toStr(payload.get("reply_content")));
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "review",
            "reply",
            review.getId(),
            "review",
            "reply review",
            request,
            null
        );
        return success(updated);
    }
}
