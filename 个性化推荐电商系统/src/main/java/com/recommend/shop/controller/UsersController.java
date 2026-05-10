package com.recommend.shop.controller;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.entity.User;
import com.recommend.shop.entity.UserAddress;
import com.recommend.shop.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UsersController extends BaseController {

    private final UserService userService;

    @GetMapping("/me")
    public Map<String, Object> profile() {
        User user = userService.getUserById(currentUserId(), false);
        if (user == null) {
            throw new BusinessException("user_not_found");
        }
        return success(user);
    }

    @PutMapping("/me")
    public Map<String, Object> updateProfile(@RequestBody Map<String, Object> payload) {
        User user = userService.getUserById(currentUserId(), false);
        if (user == null) {
            throw new BusinessException("user_not_found");
        }
        return success(userService.updateUser(user, payload));
    }

    @GetMapping("/me/addresses")
    public Map<String, Object> listAddresses() {
        List<UserAddress> addresses = userService.getAddresses(currentUserId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("page", 1);
        data.put("page_size", addresses.size());
        data.put("total", addresses.size());
        data.put("total_pages", 1);
        data.put("items", addresses);
        return success(data);
    }

    @PostMapping("/me/addresses")
    public Map<String, Object> addAddress(@RequestBody Map<String, Object> payload) {
        requireFields(payload,
            "receiver_name",
            "receiver_phone",
            "province",
            "city",
            "district",
            "detail_address"
        );
        UserAddress address = userService.addAddress(currentUserId(), payload);
        return success(address);
    }

    @PutMapping("/me/addresses/{addressId}")
    public Map<String, Object> updateAddress(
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
        UserAddress address = userService.getAddressById(currentUserId(), addressId);
        if (address == null) {
            throw new BusinessException("address_not_found");
        }
        return success(userService.updateAddress(address, payload));
    }

    @DeleteMapping("/me/addresses/{addressId}")
    public Map<String, Object> deleteAddress(@PathVariable Long addressId) {
        UserAddress address = userService.getAddressById(currentUserId(), addressId);
        if (address == null) {
            throw new BusinessException("address_not_found");
        }
        return success(userService.deleteAddress(address));
    }

    @PatchMapping("/me/addresses/{addressId}/default")
    public Map<String, Object> setDefaultAddress(@PathVariable Long addressId) {
        UserAddress address = userService.setDefaultAddress(currentUserId(), addressId);
        if (address == null) {
            throw new BusinessException("address_not_found");
        }
        return success(address);
    }
}
