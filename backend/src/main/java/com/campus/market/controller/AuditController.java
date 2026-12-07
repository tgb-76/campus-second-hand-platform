package com.campus.market.controller;

import com.campus.market.common.Result;
import com.campus.market.service.AuditService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/** 管理员审核接口（JwtInterceptor 已登录，业务层校验角色） */
@RestController
@RequestMapping("/api/admin")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/audit/pending")
    public Result<?> pending() {
        return Result.ok(auditService.pending());
    }

    @PostMapping("/audit/{itemId}")
    public Result<?> audit(@PathVariable Long itemId, @RequestParam int result,
                           @RequestParam(required = false, defaultValue = "") String reason,
                           HttpServletRequest req) {
        auditService.audit(itemId, (Long) req.getAttribute("userId"), result, reason);
        return Result.ok(null);
    }

    @PostMapping("/item/{itemId}/off")
    public Result<?> off(@PathVariable Long itemId) {
        auditService.offShelf(itemId);
        return Result.ok(null);
    }
}
