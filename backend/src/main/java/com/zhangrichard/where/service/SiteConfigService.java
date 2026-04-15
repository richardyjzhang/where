package com.zhangrichard.where.service;

import com.zhangrichard.where.entity.SiteConfig;
import com.zhangrichard.where.entity.User;
import com.zhangrichard.where.repository.SiteConfigRepository;
import com.zhangrichard.where.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SiteConfigService {

    private static final int SYSTEM_NAME_MAX = 255;

    private final SiteConfigRepository siteConfigRepository;
    private final FileService fileService;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public SiteConfig getOrCreate() {
        return siteConfigRepository
                .findById(SiteConfig.SINGLE_ID)
                .orElseGet(
                        () -> {
                            SiteConfig c = new SiteConfig();
                            c.setId(SiteConfig.SINGLE_ID);
                            return siteConfigRepository.save(c);
                        });
    }

    /** 校验当前用户为管理员，否则 403 */
    public void requireAdmin(long userId) {
        User u =
                userRepository
                        .findById(userId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未登录"));
        if (!u.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "需要管理员权限");
        }
    }

    @Transactional
    public SiteConfig updateLoginBg(MultipartFile file) {
        SiteConfig c = getOrCreate();
        fileService.deleteIfManaged(c.getLoginBg());
        c.setLoginBg(fileService.storeSiteImage(file));
        return siteConfigRepository.save(c);
    }

    @Transactional
    public SiteConfig updateLoginIcon(MultipartFile file) {
        SiteConfig c = getOrCreate();
        fileService.deleteIfManaged(c.getLoginIcon());
        c.setLoginIcon(fileService.storeSiteImage(file));
        return siteConfigRepository.save(c);
    }

    @Transactional
    public SiteConfig updateCompanyIcon(MultipartFile file) {
        SiteConfig c = getOrCreate();
        fileService.deleteIfManaged(c.getCompanyIcon());
        c.setCompanyIcon(fileService.storeSiteImage(file));
        return siteConfigRepository.save(c);
    }

    @Transactional
    public SiteConfig updateSystemName(String name) {
        String normalized = blankToNull(name);
        if (normalized != null && normalized.length() > SYSTEM_NAME_MAX) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "系统名称过长");
        }
        SiteConfig c = getOrCreate();
        c.setSystemName(normalized);
        return siteConfigRepository.save(c);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> serveLoginBg() {
        SiteConfig c = getOrCreate();
        return serveStoredSiteImage(c.getLoginBg());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> serveLoginIcon() {
        SiteConfig c = getOrCreate();
        return serveStoredSiteImage(c.getLoginIcon());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> serveCompanyIcon() {
        SiteConfig c = getOrCreate();
        return serveStoredSiteImage(c.getCompanyIcon());
    }

    @Transactional(readOnly = true)
    public Map<String, String> getSystemNameJson() {
        SiteConfig c = getOrCreate();
        String n = c.getSystemName();
        return Map.of("name", n != null ? n : "");
    }

    @Transactional
    public void updateAiConfig(String apiKey, String model) {
        SiteConfig c = getOrCreate();
        String normalizedKey = blankToNull(apiKey);
        if (normalizedKey != null) {
            c.setAiApiKey(normalizedKey);
        }
        c.setAiModel(blankToNull(model));
        siteConfigRepository.save(c);
    }

    /** 返回脱敏后的 AI 配置 */
    @Transactional(readOnly = true)
    public Map<String, String> getAiConfig() {
        SiteConfig c = getOrCreate();
        Map<String, String> result = new LinkedHashMap<>();
        String key = c.getAiApiKey();
        if (key != null && key.length() > 8) {
            result.put("apiKey", key.substring(0, 4) + "****" + key.substring(key.length() - 4));
        } else {
            result.put("apiKey", "");
        }
        result.put("model", c.getAiModel() != null ? c.getAiModel() : "");
        return result;
    }

    private ResponseEntity<Resource> serveStoredSiteImage(String stored) {
        if (stored == null || stored.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        String s = stored.trim();
        if (s.startsWith("http://") || s.startsWith("https://")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        String rel = FileService.toRelativeUnderRootOrNull(s);
        if (rel == null || !rel.startsWith(FileService.SITE_SUBDIR + "/")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        String filename = rel.substring(FileService.SITE_SUBDIR.length() + 1);
        Resource body =
                fileService
                        .getSiteImageResource(filename)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        MediaType mediaType = fileService.probeImageMediaType(filename);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic())
                .body(body);
    }

    private static String blankToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
