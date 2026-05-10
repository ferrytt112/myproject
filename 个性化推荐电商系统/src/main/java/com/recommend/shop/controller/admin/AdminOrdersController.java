package com.recommend.shop.controller.admin;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.PageResult;
import com.recommend.shop.common.ServiceResult;
import com.recommend.shop.controller.BaseController;
import com.recommend.shop.entity.Order;
import com.recommend.shop.entity.OrderItem;
import com.recommend.shop.entity.Payment;
import com.recommend.shop.service.AdminLogService;
import com.recommend.shop.service.OrderService;
import com.recommend.shop.util.PaginationUtils;
import com.recommend.shop.util.TypeUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrdersController extends BaseController {

    private final OrderService orderService;
    private final AdminLogService adminLogService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        Integer status = toInt(params.get("status"));
        Long userId = toLong(params.get("user_id"));
        String orderNo = params.get("order_no");
        PageResult<Order> result = orderService.listOrders(userId, page, pageSize, status, orderNo, false);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @GetMapping("/{orderId}")
    public Map<String, Object> detail(@PathVariable Long orderId) {
        Order order = orderService.getOrderById(orderId, null);
        if (order == null) {
            throw new BusinessException("order_not_found");
        }
        return success(buildOrderDetail(order));
    }

    @PostMapping("/{orderId}/mark-paid")
    public Map<String, Object> markPaid(
        @PathVariable Long orderId,
        @RequestBody Map<String, Object> payload,
        HttpServletRequest request
    ) {
        requireFields(payload, "pay_type");
        Order order = orderService.getOrderById(orderId, null);
        if (order == null) {
            throw new BusinessException("order_not_found");
        }
        Integer payType = TypeUtils.toInt(payload.get("pay_type"));
        ServiceResult<Payment> result = orderService.payOrder(order, payType);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "order",
            "pay",
            order.getId(),
            "order",
            "mark order " + order.getOrderNo() + " paid",
            request,
            null
        );
        return success(buildOrderDetail(order));
    }

    @PostMapping("/{orderId}/ship")
    public Map<String, Object> ship(@PathVariable Long orderId, HttpServletRequest request) {
        Order order = orderService.getOrderById(orderId, null);
        if (order == null) {
            throw new BusinessException("order_not_found");
        }
        ServiceResult<Order> result = orderService.shipOrder(order);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "order",
            "ship",
            order.getId(),
            "order",
            "ship order " + order.getOrderNo(),
            request,
            null
        );
        return success(result.data());
    }

    @PostMapping("/{orderId}/complete")
    public Map<String, Object> complete(@PathVariable Long orderId, HttpServletRequest request) {
        Order order = orderService.getOrderById(orderId, null);
        if (order == null) {
            throw new BusinessException("order_not_found");
        }
        ServiceResult<Order> result = orderService.confirmOrder(order);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "order",
            "complete",
            order.getId(),
            "order",
            "complete order " + order.getOrderNo(),
            request,
            null
        );
        return success(result.data());
    }

    @PostMapping("/{orderId}/cancel")
    public Map<String, Object> cancel(@PathVariable Long orderId, HttpServletRequest request) {
        Order order = orderService.getOrderById(orderId, null);
        if (order == null) {
            throw new BusinessException("order_not_found");
        }
        ServiceResult<Order> result = orderService.cancelOrder(order);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "order",
            "cancel",
            order.getId(),
            "order",
            "cancel order " + order.getOrderNo(),
            request,
            null
        );
        return success(result.data());
    }

    @PostMapping("/{orderId}/refund")
    public Map<String, Object> refund(@PathVariable Long orderId, HttpServletRequest request) {
        Order order = orderService.getOrderById(orderId, null);
        if (order == null) {
            throw new BusinessException("order_not_found");
        }
        ServiceResult<Order> result = orderService.refundOrder(order);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        adminLogService.recordLog(
            currentUserId(),
            "admin",
            "order",
            "refund",
            order.getId(),
            "order",
            "refund order " + order.getOrderNo(),
            request,
            null
        );
        return success(result.data());
    }

    private Map<String, Object> buildOrderDetail(Order order) {
        List<OrderItem> items = orderService.getOrderItems(order.getId());
        Payment payment = orderService.getPaymentByOrder(order.getId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("order", order);
        data.put("items", items);
        data.put("payment", payment);
        return data;
    }
}
