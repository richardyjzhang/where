package com.zhangrichard.where.controller;

import com.zhangrichard.where.service.SiteConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/site-config")
@RequiredArgsConstructor
public class SiteConfigController {

    private final SiteConfigService siteConfigService;

    /** 无需登录 */
    @GetMapping("/login-bg")
    public ResponseEntity<Resource> loginBg() {
        return siteConfigService.serveLoginBg();
    }

    /** 无需登录 */
    @GetMapping("/login-icon")
    public ResponseEntity<Resource> loginIcon() {
        return siteConfigService.serveLoginIcon();
    }

    /** 需登录 */
    @GetMapping("/company-icon")
    public ResponseEntity<Resource> companyIcon() {
        return siteConfigService.serveCompanyIcon();
    }

    /** 需登录 */
    @GetMapping("/system-name")
    public Map<String, String> systemName() {
        return siteConfigService.getSystemNameJson();
    }
}
