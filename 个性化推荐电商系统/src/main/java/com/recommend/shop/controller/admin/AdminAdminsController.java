package com.recommend.shop.controller.admin;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.common.PageResult;
import com.recommend.shop.common.ServiceResult;
import com.recommend.shop.controller.BaseController;
import com.recommend.shop.entity.Admin;
import com.recommend.shop.service.AdminLogService;
import com.recommend.shop.service.AdminService;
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

import java.util.Map;

@RestController
@RequestMapping("/api/admin/admins")
@RequiredArgsConstructor
public class AdminAdminsController extends BaseController {

    private final AdminService adminService;
    private final AdminLogService adminLogService;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        String keyword = params.get("keyword");
        Integer status = toInt(params.get("status"));
        Integer role = toInt(params.get("role"));
        PageResult<Admin> result = adminService.listAdmins(page, pageSize, keyword, status, role);
        return success(PaginationUtils.buildPagination(page, pageSize, result.total(), result.records()));
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        requireFields(payload, "username");
        Admin currentAdmin = adminService.getAdminById(currentUserId(), false);
        String adminName = currentAdmin == null ? "admin" : currentAdmin.getUsername();
        ServiceResult<Admin> result = adminService.createAdmin(payload);
        if (!result.isSuccess()) {
            throw new BusinessException(result.error());
        }
        Admin admin = result.data();
        adminLogService.recordLog(
            currentUserId(),
            adminName,
            "admin",
            "add",
            admin.getId(),
            "admin",
            "create admin " + admin.getUsername(),
            request,
            null
        );
        return success(admin);
    }

    @PutMapping("/{adminId}")
    public Map<String, Object> update(
        @PathVariable Long adminId,
        @RequestBody Map<String, Object> payload,
        HttpServletRequest request
    ) {
        Admin currentAdmin = adminService.getAdminById(currentUserId(), false);
        String adminName = currentAdmin == null ? "admin" : currentAdmin.getUsername();
        Admin admin = adminService.getAdminById(adminId, false);
        if (admin == null) {
            throw new BusinessException("admin_not_found");
        }
        Admin updated = adminService.updateAdmin(admin, payload);
        adminLogService.recordLog(
            currentUserId(),
            adminName,
            "admin",
            "update",
            admin.getId(),
            "admin",
            "update admin " + admin.getUsername(),
            request,
            null
        );
        return success(updated);
    }

    @DeleteMapping("/{adminId}")
    public Map<String, Object> delete(@PathVariable Long adminId, HttpServletRequest request) {
        Admin currentAdmin = adminService.getAdminById(currentUserId(), false);
        String adminName = currentAdmin == null ? "admin" : currentAdmin.getUsername();
        Admin admin = adminService.getAdminById(adminId, false);
        if (admin == null) {
            throw new BusinessException("admin_not_found");
        }
        Admin deleted = adminService.softDeleteAdmin(admin);
        adminLogService.recordLog(
            currentUserId(),
            adminName,
            "admin",
            "delete",
            admin.getId(),
            "admin",
            "delete admin " + admin.getUsername(),
            request,
            null
        );
        return success(deleted);
    }

    @PatchMapping("/{adminId}/status")
    public Map<String, Object> toggleStatus(@PathVariable Long adminId, HttpServletRequest request) {
        Admin currentAdmin = adminService.getAdminById(currentUserId(), false);
        String adminName = currentAdmin == null ? "admin" : currentAdmin.getUsername();
        Admin admin = adminService.getAdminById(adminId, false);
        if (admin == null) {
            throw new BusinessException("admin_not_found");
        }
        Admin updated = adminService.toggleAdminStatus(admin);
        adminLogService.recordLog(
            currentUserId(),
            adminName,
            "admin",
            "status",
            admin.getId(),
            "admin",
            "toggle admin status " + admin.getUsername(),
            request,
            null
        );
        return success(updated);
    }

    @PostMapping("/{adminId}/reset")
    public Map<String, Object> reset(@PathVariable Long adminId, HttpServletRequest request) {
        Admin currentAdmin = adminService.getAdminById(currentUserId(), false);
        String adminName = currentAdmin == null ? "admin" : currentAdmin.getUsername();
        Admin admin = adminService.getAdminById(adminId, false);
        if (admin == null) {
            throw new BusinessException("admin_not_found");
        }
        Admin updated = adminService.resetAdminPassword(admin);
        adminLogService.recordLog(
            currentUserId(),
            adminName,
            "admin",
            "reset",
            admin.getId(),
            "admin",
            "reset admin password " + admin.getUsername(),
            request,
            null
        );
        return success(updated);
    }
}
