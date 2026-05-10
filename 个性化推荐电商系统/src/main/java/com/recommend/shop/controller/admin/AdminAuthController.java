package com.recommend.shop.controller.admin;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.ServiceResult;
import com.recommend.shop.controller.BaseController;
import com.recommend.shop.entity.Admin;
import com.recommend.shop.security.JwtService;
import com.recommend.shop.service.AdminLogService;
import com.recommend.shop.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController extends BaseController {

    private final AdminService adminService;
    private final AdminLogService adminLogService;
    private final JwtService jwtService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        requireFields(payload, "username", "password");
        String username = String.valueOf(payload.get("username"));
        String password = String.valueOf(payload.get("password"));
        ServiceResult<Admin> result = adminService.authenticateAdmin(username, password, request.getRemoteAddr());
        if (!result.isSuccess()) {
            throw new BusinessException("用户名或密码错误");
        }
        Admin admin = result.data();
        String token = jwtService.generateToken(admin.getId(), "admin");
        adminLogService.recordLog(
            admin.getId(),
            admin.getUsername(),
            "login",
            "login",
            admin.getId(),
            "admin",
            "admin login",
            request,
            null
        );
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("admin", admin);
        return success(data);
    }

    @GetMapping("/me")
    public Map<String, Object> me() {
        Admin admin = adminService.getAdminById(currentUserId(), false);
        if (admin == null) {
            throw new BusinessException("admin_not_found");
        }
        return success(admin);
    }
}
