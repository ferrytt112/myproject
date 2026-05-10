package com.recommend.shop.controller.admin;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.PageResult;
import com.recommend.shop.common.ServiceResult;
import com.recommend.shop.controller.BaseController;
import com.recommend.shop.entity.Admin;
import com.recommend.shop.entity.Cart;
import com.recommend.shop.entity.User;
import com.recommend.shop.entity.UserAddress;
import com.recommend.shop.entity.UserBehavior;
import com.recommend.shop.entity.UserFavorite;
import com.recommend.shop.service.AdminLogService;
import com.recommend.shop.service.AdminService;
import com.recommend.shop.service.BehaviorService;
import com.recommend.shop.service.CartService;
import com.recommend.shop.service.UserService;
import com.recommend.shop.util.PaginationUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUsersController extends BaseController {

    private final UserService userService;
    private final AdminService adminService;
    private final AdminLogService adminLogService;
    private final CartService cartService;
    private final BehaviorService behaviorService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        String keyword = params.get("keyword");
        Integer status = toInt(params.get("status"));
        PageResult<User> result = userService.listUsers(keyword, status, page, pageSize);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        requireFields(payload, "username", "password");
        Long currentAdminId = currentUserId();
        Admin currentAdmin = adminService.getAdminById(currentAdminId, false);
        String adminName = currentAdmin == null ? "admin" : currentAdmin.getUsername();
        ServiceResult<User> result = userService.registerUser(payload);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        User user = result.data();
        adminLogService.recordLog(
            currentAdminId,
            adminName,
            "user",
            "add",
            user.getId(),
            "user",
            "create user " + user.getUsername(),
            request,
            null
        );
        return success(user);
    }

    @GetMapping("/{userId}")
    public Map<String, Object> detail(@PathVariable Long userId) {
        User user = userService.getUserById(userId, false);
        if (user == null) {
            throw new BusinessException("user_not_found");
        }
        return success(user);
    }

    @PutMapping("/{userId}")
    public Map<String, Object> update(
        @PathVariable Long userId,
        @RequestBody Map<String, Object> payload,
        HttpServletRequest request
    ) {
        Long currentAdminId = currentUserId();
        Admin currentAdmin = adminService.getAdminById(currentAdminId, false);
        String adminName = currentAdmin == null ? "admin" : currentAdmin.getUsername();
        User user = userService.getUserById(userId, false);
        if (user == null) {
            throw new BusinessException("user_not_found");
        }
        User updated = userService.updateUser(user, payload);
        adminLogService.recordLog(
            currentAdminId,
            adminName,
            "user",
            "update",
            user.getId(),
            "user",
            "update user " + user.getUsername(),
            request,
            null
        );
        return success(updated);
    }

    @DeleteMapping("/{userId}")
    public Map<String, Object> delete(@PathVariable Long userId, HttpServletRequest request) {
        Long currentAdminId = currentUserId();
        Admin currentAdmin = adminService.getAdminById(currentAdminId, false);
        String adminName = currentAdmin == null ? "admin" : currentAdmin.getUsername();
        User user = userService.getUserById(userId, false);
        if (user == null) {
            throw new BusinessException("user_not_found");
        }
        User deleted = userService.softDeleteUser(user);
        adminLogService.recordLog(
            currentAdminId,
            adminName,
            "user",
            "delete",
            user.getId(),
            "user",
            "delete user " + user.getUsername(),
            request,
            null
        );
        return success(deleted);
    }

    @PatchMapping("/{userId}/status")
    public Map<String, Object> toggleStatus(@PathVariable Long userId, HttpServletRequest request) {
        Long currentAdminId = currentUserId();
        Admin currentAdmin = adminService.getAdminById(currentAdminId, false);
        String adminName = currentAdmin == null ? "admin" : currentAdmin.getUsername();
        User user = userService.getUserById(userId, false);
        if (user == null) {
            throw new BusinessException("user_not_found");
        }
        int newStatus = user.getStatus() != null && user.getStatus() == 1 ? 0 : 1;
        User updated = userService.setUserStatus(user, newStatus);
        adminLogService.recordLog(
            currentAdminId,
            adminName,
            "user",
            "status",
            user.getId(),
            "user",
            "toggle user status " + user.getUsername(),
            request,
            null
        );
        return success(updated);
    }

    @GetMapping("/{userId}/addresses")
    public Map<String, Object> addresses(@PathVariable Long userId, @RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        List<UserAddress> addresses = userService.getAddresses(userId);
        int total = addresses.size();
        int start = Math.max(0, (page - 1) * pageSize);
        int end = Math.min(total, start + pageSize);
        List<UserAddress> sliced = start >= end ? List.of() : addresses.subList(start, end);
        return success(PaginationUtils.buildPagination(page, pageSize, total, sliced));
    }

    @PostMapping("/{userId}/addresses")
    public Map<String, Object> addAddress(@PathVariable Long userId, @RequestBody Map<String, Object> payload) {
        requireFields(payload,
            "receiver_name",
            "receiver_phone",
            "province",
            "city",
            "district",
            "detail_address"
        );
        return success(userService.addAddress(userId, payload));
    }

    @PutMapping("/{userId}/addresses/{addressId}")
    public Map<String, Object> updateAddress(
        @PathVariable Long userId,
        @PathVariable Long addressId,
        @RequestBody Map<String, Object> payload
    ) {
        requireFields(payload,
            "receiver_name",
            "receiver_phone",
            "province",
            "city",
            "district",
            "detail_address"
        );
        UserAddress address = userService.getAddressById(userId, addressId);
        if (address == null) {
            throw new BusinessException("address_not_found");
        }
        return success(userService.updateAddress(address, payload));
    }

    @DeleteMapping("/{userId}/addresses/{addressId}")
    public Map<String, Object> deleteAddress(@PathVariable Long userId, @PathVariable Long addressId) {
        UserAddress address = userService.getAddressById(userId, addressId);
        if (address == null) {
            throw new BusinessException("address_not_found");
        }
        return success(userService.deleteAddress(address));
    }

    @GetMapping("/{userId}/cart")
    public Map<String, Object> cart(@PathVariable Long userId, @RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        List<Cart> items = cartService.listCartItems(userId);
        int total = items.size();
        int start = Math.max(0, (page - 1) * pageSize);
        int end = Math.min(total, start + pageSize);
        List<Cart> sliced = start >= end ? List.of() : items.subList(start, end);
        return success(PaginationUtils.buildPagination(page, pageSize, total, sliced));
    }

    @GetMapping("/{userId}/behaviors")
    public Map<String, Object> behaviors(@PathVariable Long userId, @RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        PageResult<UserBehavior> result = behaviorService.listBehaviors(userId, page, pageSize);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @GetMapping("/{userId}/favorites")
    public Map<String, Object> favorites(@PathVariable Long userId, @RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        PageResult<UserFavorite> result = behaviorService.listFavorites(userId, page, pageSize);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }
}
