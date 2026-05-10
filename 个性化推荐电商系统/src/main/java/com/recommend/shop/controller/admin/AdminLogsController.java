package com.recommend.shop.controller.admin;

import com.recommend.shop.common.PageResult;
import com.recommend.shop.controller.BaseController;
import com.recommend.shop.entity.AdminLog;
import com.recommend.shop.service.AdminLogService;
import com.recommend.shop.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/logs")
@RequiredArgsConstructor
public class AdminLogsController extends BaseController {

    private final AdminLogService adminLogService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        String module = params.get("module");
        String action = params.get("action");
        Long adminId = toLong(params.get("admin_id"));
        PageResult<AdminLog> result = adminLogService.listLogs(page, pageSize, module, action, adminId);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }
}
