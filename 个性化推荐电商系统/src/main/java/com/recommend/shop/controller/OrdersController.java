package com.recommend.shop.controller;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.PageResult;
import com.recommend.shop.common.ServiceResult;
import com.recommend.shop.entity.Order;
import com.recommend.shop.entity.OrderItem;
import com.recommend.shop.entity.Payment;
import com.recommend.shop.entity.UserAddress;
import com.recommend.shop.service.OrderService;
import com.recommend.shop.service.UserService;
import com.recommend.shop.util.PaginationUtils;
import com.recommend.shop.util.TypeUtils;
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
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrdersController extends BaseController {

    private final OrderService orderService;
    private final UserService userService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        Integer status = toInt(params.get("status"));
        PageResult<Order> result = orderService.listOrders(currentUserId(), page, pageSize, status, null, false);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @PostMapping
    @SuppressWarnings("unchecked")
    public Map<String, Object> create(@RequestBody Map<String, Object> payload) {
        requireFields(payload, "address_id", "items");
        Long userId = currentUserId();
        Long addressId = TypeUtils.toLong(payload.get("address_id"));
        UserAddress address = userService.getAddressById(userId, addressId);
        if (address == null) {
            throw new BusinessException("address_not_found");
        }
        List<Map<String, Object>> items = (List<Map<String, Object>>) payload.get("items");
        String remark = TypeUtils.toStr(payload.get("remark"));
        boolean useCart = Boolean.TRUE.equals(TypeUtils.toBool(payload.get("use_cart")));
        ServiceResult<Order> result = orderService.createOrder(userId, items, address, remark, useCart);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        return success(result.data());
    }

    @GetMapping("/{orderId}")
    public Map<String, Object> detail(@PathVariable Long orderId) {
        Long userId = currentUserId();
        Order order = orderService.getOrderById(orderId, userId);
        if (order == null) {
            throw new BusinessException("order_not_found");
        }
        return success(buildOrderDetail(order));
    }

    @PostMapping("/{orderId}/pay")
    public Map<String, Object> pay(@PathVariable Long orderId, @RequestBody Map<String, Object> payload) {
        requireFields(payload, "pay_type");
        Long userId = currentUserId();
        Order order = orderService.getOrderById(orderId, userId);
        if (order == null) {
            throw new BusinessException("order_not_found");
        }
        Integer payType = TypeUtils.toInt(payload.get("pay_type"));
        ServiceResult<Payment> result = orderService.payOrder(order, payType);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        return success(buildOrderDetail(order));
    }

    @PostMapping("/{orderId}/cancel")
    public Map<String, Object> cancel(@PathVariable Long orderId) {
        Long userId = currentUserId();
        Order order = orderService.getOrderById(orderId, userId);
        if (order == null) {
            throw new BusinessException("order_not_found");
        }
        ServiceResult<Order> result = orderService.cancelOrder(order);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        return success(result.data());
    }

    @PostMapping("/{orderId}/confirm")
    public Map<String, Object> confirm(@PathVariable Long orderId) {
        Long userId = currentUserId();
        Order order = orderService.getOrderById(orderId, userId);
        if (order == null) {
            throw new BusinessException("order_not_found");
        }
        ServiceResult<Order> result = orderService.confirmOrder(order);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        return success(result.data());
    }

    @PostMapping("/{orderId}/refund")
    public Map<String, Object> refund(@PathVariable Long orderId) {
        Long userId = currentUserId();
        Order order = orderService.getOrderById(orderId, userId);
        if (order == null) {
            throw new BusinessException("order_not_found");
        }
        ServiceResult<Order> result = orderService.refundOrder(order);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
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
