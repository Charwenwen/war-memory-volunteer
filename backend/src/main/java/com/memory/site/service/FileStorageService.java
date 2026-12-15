package com.memory.site.service;

import com.memory.site.config.ApiException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class FileStorageService {
    private static final List<String> SEED_IMAGES = List.of(
            "memorial-hall.jpg",
            "survivors.jpg",
            "committee-1937.jpg",
            "rabe-house.jpg",
            "cross.jpg"
    );

    private final Path uploadDir;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void initialize() {
        try {
            Files.createDirectories(uploadDir);
            Path seedDir = uploadDir.resolve("seed");
            Files.createDirectories(seedDir);
            for (String name : SEED_IMAGES) {
                Path target = seedDir.resolve(name);
                if (Files.exists(target)) continue;
                ClassPathResource resource = new ClassPathResource("seed-images/" + name);
                if (!resource.exists()) continue;
                try (InputStream input = resource.getInputStream()) {
                    Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("无法初始化上传目录", ex);
        }
    }

    public StoredFile store(MultipartFile file, Long activityId) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "请选择要上传的图片");
        }
        if (file.getSize() > 8L * 1024 * 1024) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "单张图片不能超过 8MB");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!contentType.startsWith("image/")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "只能上传 JPG、PNG 或 WebP 图片");
        }
        String extension = extensionFor(contentType, file.getOriginalFilename());
        String original = cleanName(file.getOriginalFilename());
        String storedName = UUID.randomUUID() + extension;
        Path activityDir = uploadDir.resolve(String.valueOf(activityId)).normalize();
        if (!activityDir.startsWith(uploadDir)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "上传路径无效");
        }
        try {
            Files.createDirectories(activityDir);
            Path target = activityDir.resolve(storedName).normalize();
            if (!target.startsWith(activityDir)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "上传路径无效");
            }
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return new StoredFile("/uploads/" + activityId + "/" + storedName, original);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "图片保存失败");
        }
    }

    private String extensionFor(String contentType, String originalName) {
        if (contentType.contains("png")) return ".png";
        if (contentType.contains("webp")) return ".webp";
        if (contentType.contains("jpeg") || contentType.contains("jpg")) return ".jpg";
        if (originalName != null) {
            String lower = originalName.toLowerCase(Locale.ROOT);
            if (lower.endsWith(".png")) return ".png";
            if (lower.endsWith(".webp")) return ".webp";
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return ".jpg";
        }
        return ".jpg";
    }

    private String cleanName(String originalName) {
        if (originalName == null || originalName.isBlank()) return "upload.jpg";
        String name = Paths.get(originalName).getFileName().toString().replaceAll("[\\r\\n]", "");
        return name.length() > 220 ? name.substring(0, 220) : name;
    }

    public record StoredFile(String path, String originalFilename) {}
}
