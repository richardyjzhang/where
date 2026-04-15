package com.zhangrichard.where.service;

import com.zhangrichard.where.config.FileStorageProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    /**
     * 历史兼容：旧链接曾使用此前缀；封面访问请使用 {@code GET /api/products/{id}/cover}。
     */
    public static final String PRODUCT_COVER_URL_PREFIX = "/api/products/covers/";

    private static final String LEGACY_FILES_URL_PREFIX = "/api/files/";

    private static final String PRODUCT_SUBDIR = "products";

    /** 站点展示图（登录背景、icon 等） */
    public static final String SITE_SUBDIR = "site";

    /** 上传封面允许的扩展名（小写比较，jpeg 落盘为 .jpg） */
    private static final Set<String> UPLOAD_ALLOWED_EXT = Set.of("jpg", "jpeg", "png");

    /** 磁盘上已存在文件的扩展名（含历史数据），用于预览路径校验 */
    private static final Set<String> STORED_READ_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final FileStorageProperties storageProperties;

    /**
     * 保存到 {@code <root>/<subdir>/}，返回相对存储根的路径（正斜杠，如 {@code products/uuid.jpg}），用于写入数据库。
     */
    public String storeUnderSubdir(String subdir, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择文件");
        }
        String ext = normalizeUploadExtension(file.getOriginalFilename());
        if (ext == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "封面仅支持 PNG、JPG、JPEG");
        }
        String safeSubdir = subdir.replace('\\', '/').replaceAll("^/+|/+$", "");
        if (safeSubdir.isEmpty() || safeSubdir.contains("..")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "非法子目录");
        }
        Path root = Paths.get(storageProperties.getRootPath()).toAbsolutePath().normalize();
        Path dir = root.resolve(safeSubdir).normalize();
        if (!dir.startsWith(root)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "非法子目录");
        }
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "无法创建存储目录");
        }
        String storedName = UUID.randomUUID() + "." + ext;
        Path target = dir.resolve(storedName).normalize();
        if (!target.startsWith(dir)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "非法文件名");
        }
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "文件保存失败");
        }
        return safeSubdir + "/" + storedName;
    }

    public String storeProductImage(MultipartFile file) {
        return storeUnderSubdir(PRODUCT_SUBDIR, file);
    }

    public String storeSiteImage(MultipartFile file) {
        return storeUnderSubdir(SITE_SUBDIR, file);
    }

    /**
     * 解析 {@code site/} 下已存在的图片文件；{@code filename} 仅为文件名（不含目录）。
     */
    public Optional<Resource> getSiteImageResource(String filename) {
        if (!isSafeProductStoredName(filename)) {
            return Optional.empty();
        }
        Path root = Paths.get(storageProperties.getRootPath()).toAbsolutePath().normalize();
        Path siteDir = root.resolve(SITE_SUBDIR).normalize();
        Path resolved = siteDir.resolve(filename).normalize();
        if (!resolved.startsWith(siteDir)) {
            return Optional.empty();
        }
        if (!Files.isRegularFile(resolved)) {
            return Optional.empty();
        }
        return Optional.of(new FileSystemResource(resolved));
    }

    /**
     * 解析 {@code products/} 下已存在的图片文件，用于预览接口；文件名非法或不存在则返回 empty。
     */
    public Optional<Resource> getProductImageResource(String filename) {
        if (!isSafeProductStoredName(filename)) {
            return Optional.empty();
        }
        Path root = Paths.get(storageProperties.getRootPath()).toAbsolutePath().normalize();
        Path productsDir = root.resolve(PRODUCT_SUBDIR).normalize();
        Path resolved = productsDir.resolve(filename).normalize();
        if (!resolved.startsWith(productsDir)) {
            return Optional.empty();
        }
        if (!Files.isRegularFile(resolved)) {
            return Optional.empty();
        }
        return Optional.of(new FileSystemResource(resolved));
    }

    /** 根据扩展名返回 Content-Type，供预览响应使用 */
    public MediaType probeImageMediaType(String filename) {
        int dot = filename == null ? -1 : filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        String ext = filename.substring(dot + 1).trim().toLowerCase(Locale.ROOT);
        if ("jpeg".equals(ext)) {
            ext = "jpg";
        }
        return switch (ext) {
            case "jpg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "gif" -> MediaType.IMAGE_GIF;
            case "webp" -> MediaType.parseMediaType("image/webp");
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }

    private static boolean isSafeProductStoredName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        String n = name.trim();
        if (n.length() > 220) {
            return false;
        }
        for (int i = 0; i < n.length(); i++) {
            char c = n.charAt(i);
            if (c == '/' || c == '\\' || c == 0) {
                return false;
            }
        }
        if (n.contains("..")) {
            return false;
        }
        int dot = n.lastIndexOf('.');
        if (dot < 1 || dot == n.length() - 1) {
            return false;
        }
        String ext = n.substring(dot + 1).trim().toLowerCase(Locale.ROOT);
        if ("jpeg".equals(ext)) {
            ext = "jpg";
        }
        return STORED_READ_EXT.contains(ext);
    }

    /**
     * 删除存储根目录下的托管文件。{@code stored} 为相对路径（如 {@code products/a.jpg}），或兼容旧数据中的完整
     * URL；外链（http/https）则忽略。
     */
    public void deleteIfManaged(String stored) {
        String rel = toRelativeUnderRootOrNull(stored);
        if (rel == null) {
            return;
        }
        Path root = Paths.get(storageProperties.getRootPath()).toAbsolutePath().normalize();
        Path filePath = root.resolve(rel).normalize();
        if (!filePath.startsWith(root)) {
            return;
        }
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException ignored) {
            // 删除失败不阻断业务
        }
    }

    /**
     * @return 相对存储根的路径，正斜杠；无法解析或非本机托管则 {@code null}
     */
    static String toRelativeUnderRootOrNull(String stored) {
        if (stored == null || stored.isBlank()) {
            return null;
        }
        String u = stored.trim();
        if (u.startsWith("http://") || u.startsWith("https://")) {
            return null;
        }
        u = u.replace('\\', '/');
        if (u.startsWith(PRODUCT_COVER_URL_PREFIX)) {
            String fn = u.substring(PRODUCT_COVER_URL_PREFIX.length());
            if (fn.isEmpty() || fn.contains("/") || fn.contains("..")) {
                return null;
            }
            u = PRODUCT_SUBDIR + "/" + fn;
        } else if (u.startsWith(LEGACY_FILES_URL_PREFIX)) {
            u = u.substring(LEGACY_FILES_URL_PREFIX.length());
        }
        u = u.replace('\\', '/');
        while (u.startsWith("/")) {
            u = u.substring(1);
        }
        if (u.isEmpty() || u.contains("..")) {
            return null;
        }
        return u;
    }

    /** 上传文件扩展名：仅 png / jpg / jpeg（不区分大小写），返回用于落盘的小写扩展名（jpeg→jpg） */
    private static String normalizeUploadExtension(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return null;
        }
        int dot = originalFilename.lastIndexOf('.');
        if (dot < 0 || dot == originalFilename.length() - 1) {
            return null;
        }
        String ext = originalFilename.substring(dot + 1).trim().toLowerCase(Locale.ROOT);
        if (!UPLOAD_ALLOWED_EXT.contains(ext)) {
            return null;
        }
        if ("jpeg".equals(ext)) {
            return "jpg";
        }
        return ext;
    }
}
