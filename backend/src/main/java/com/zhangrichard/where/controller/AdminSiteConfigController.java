package com.zhangrichard.where.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.zhangrichard.where.dto.SystemNameBody;
import com.zhangrichard.where.entity.SiteConfig;
import com.zhangrichard.where.service.SiteConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/site-config")
@RequiredArgsConstructor
public class AdminSiteConfigController {

    private final SiteConfigService siteConfigService;

    @PostMapping("/login-bg")
    public SiteConfig uploadLoginBg(@RequestParam("file") MultipartFile file) {
        siteConfigService.requireAdmin(StpUtil.getLoginIdAsLong());
        return siteConfigService.updateLoginBg(file);
    }

    @PostMapping("/login-icon")
    public SiteConfig uploadLoginIcon(@RequestParam("file") MultipartFile file) {
        siteConfigService.requireAdmin(StpUtil.getLoginIdAsLong());
        return siteConfigService.updateLoginIcon(file);
    }

    @PostMapping("/company-icon")
    public SiteConfig uploadCompanyIcon(@RequestParam("file") MultipartFile file) {
        siteConfigService.requireAdmin(StpUtil.getLoginIdAsLong());
        return siteConfigService.updateCompanyIcon(file);
    }

    @PostMapping("/system-name")
    public SiteConfig updateSystemName(@RequestBody SystemNameBody body) {
        siteConfigService.requireAdmin(StpUtil.getLoginIdAsLong());
        return siteConfigService.updateSystemName(body != null ? body.name() : null);
    }
}
