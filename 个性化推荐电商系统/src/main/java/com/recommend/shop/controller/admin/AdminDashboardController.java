package com.recommend.shop.controller.admin;

import com.recommend.shop.controller.BaseController;
import com.recommend.shop.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController extends BaseController {

    private final DashboardService dashboardService;

    @GetMapping
    public Map<String, Object> stats() {
        return success(dashboardService.getDashboardStats());
    }
}
