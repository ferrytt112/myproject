package com.recommend.shop.controller.admin;

import com.recommend.shop.common.PageResult;
import com.recommend.shop.controller.BaseController;
import com.recommend.shop.entity.Payment;
import com.recommend.shop.service.PaymentService;
import com.recommend.shop.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/payments")
@RequiredArgsConstructor
public class AdminPaymentsController extends BaseController {

    private final PaymentService paymentService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        Long userId = toLong(params.get("user_id"));
        Integer payStatus = toInt(params.get("pay_status"));
        PageResult<Payment> result = paymentService.listPayments(page, pageSize, userId, payStatus);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }
}
