package com.recommend.shop.config;

import com.recommend.shop.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.boot.context.event.ApplicationReadyEvent;

@Component
@RequiredArgsConstructor
public class StartupTasks {

    private final AdminService adminService;
    private final Environment environment;

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        adminService.ensureDefaultAdmin();
        String port = environment.getProperty("local.server.port", environment.getProperty("server.port", "8001"));
        String base = "http://127.0.0.1:" + port;
        System.out.println("========================================");
        System.out.println("后端服务已启动，访问地址如下：");
        System.out.println("本地首页: " + base + "/");
        System.out.println("用户前端: " + base + "/static/user/index.html");
        System.out.println("管理前端: " + base + "/static/admin/index.html");
        System.out.println("健康检查: " + base + "/health");
        System.out.println("========================================");
    }
}
