package com.zhangrichard.where.service;

import com.zhangrichard.where.config.FileStorageProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    /** 与 Web 映射一致：{@code /api/files/**} 对应磁盘根目录下的相对路径 */
    public static final String PUBLIC_URL_PREFIX = "/api/files/";

    private static final Set<String> ALLOWED_IMAGE_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final FileStorageProperties storageProperties;

    /**
     * 保存到 {@code <root>/<subdir>/}，返回可供前端直接使用的公开 URL 路径（以 {@link #PUBLIC_URL_PREFIX} 开头）。
     */
    public String storeUnderSubdir(String subdir, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择文件");
        }
        String ext = normalizeImageExtension(file.getOriginalFilename());
        if (ext == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "仅支持 jpg、png、gif、webp 图片");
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
        String rel = safeSubdir + "/" + storedName;
        return PUBLIC_URL_PREFIX + rel.replace('\\', '/');
    }

    public String storeProductImage(MultipartFile file) {
        return storeUnderSubdir("products", file);
    }

    /**
     * 删除由本服务写入、且路径在根目录下的文件（用于外链 URL 则忽略）。
     */
    public void deleteIfManaged(String publicUrlOrNull) {
        if (publicUrlOrNull == null || publicUrlOrNull.isBlank()) {
            return;
        }
        String u = publicUrlOrNull.trim();
        if (!u.startsWith(PUBLIC_URL_PREFIX)) {
            return;
        }
        String rel = u.substring(PUBLIC_URL_PREFIX.length()).replace('\\', '/');
        if (rel.isEmpty() || rel.contains("..")) {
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

    private static String normalizeImageExtension(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return null;
        }
        int dot = originalFilename.lastIndexOf('.');
        if (dot < 0 || dot == originalFilename.length() - 1) {
            return null;
        }
        String ext = originalFilename.substring(dot + 1).trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_IMAGE_EXT.contains(ext)) {
            return null;
        }
        if ("jpeg".equals(ext)) {
            return "jpg";
        }
        return ext;
    }
}
