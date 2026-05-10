package com.recommend.shop.controller;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.ServiceResult;
import com.recommend.shop.entity.User;
import com.recommend.shop.security.JwtService;
import com.recommend.shop.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController extends BaseController {

    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        requireFields(payload, "username", "password");
        String username = String.valueOf(payload.get("username"));
        String password = String.valueOf(payload.get("password"));
        ServiceResult<User> result = userService.authenticateUser(username, password, request.getRemoteAddr());
        if (!result.isSuccess()) {
            throw new BusinessException("用户名或密码错误");
        }
        User user = result.data();
        String token = jwtService.generateToken(user.getId(), "user");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("user", user);
        return success(data);
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        requireFields(payload, "username", "password");
        payload.put("login_ip", request.getRemoteAddr());
        ServiceResult<User> result = userService.registerUser(payload);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        User user = result.data();
        String token = jwtService.generateToken(user.getId(), "user");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("user", user);
        return success(data);
    }
}
