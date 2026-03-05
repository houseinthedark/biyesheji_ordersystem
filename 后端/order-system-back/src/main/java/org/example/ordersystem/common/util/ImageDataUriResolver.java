package org.example.ordersystem.common.util;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ImageDataUriResolver {

    // 1x1 透明 PNG，兜底避免前端继续请求不存在的静态 URL
    private static final String FALLBACK_DATA_URI =
            "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII=";

    private final Map<String, String> cache = new ConcurrentHashMap<>();

    public String normalize(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return raw;
        }
        String value = raw.trim();

        if (value.startsWith("data:image")) {
            return value;
        }
        if (isLikelyBase64(value)) {
            return "data:image/png;base64," + value;
        }

        String resolved = cache.get(value);
        if (resolved != null) {
            return resolved;
        }

        String path = extractPath(value);
        if (path == null) {
            cache.put(value, value);
            return value;
        }

        byte[] bytes = tryLoadBytes(path);
        if (bytes != null && bytes.length > 0) {
            String dataUri = "data:" + mimeType(path) + ";base64," + Base64.getEncoder().encodeToString(bytes);
            cache.put(value, dataUri);
            return dataUri;
        }

        // 本地静态文件找不到时，返回 base64 占位图，避免前端继续发起 404 请求
        if (isLocalOrLegacyStatic(value, path)) {
            cache.put(value, FALLBACK_DATA_URI);
            return FALLBACK_DATA_URI;
        }

        cache.put(value, value);
        return value;
    }

    private boolean isLikelyBase64(String value) {
        return value.length() > 80 && value.matches("^[A-Za-z0-9+/=]+$");
    }

    private String extractPath(String value) {
        if (value.startsWith("/static/") || value.startsWith("static/")) {
            return ensureStaticPrefix(value);
        }
        if (value.startsWith("http://") || value.startsWith("https://")) {
            try {
                URI uri = URI.create(value);
                String p = uri.getPath();
                if (p == null || p.isEmpty()) {
                    return null;
                }
                return ensureStaticPrefix(p);
            } catch (Exception ignore) {
                return null;
            }
        }
        return null;
    }

    private String ensureStaticPrefix(String path) {
        String p = path.startsWith("/") ? path.substring(1) : path;
        return p.startsWith("static/") ? p : ("static/" + p);
    }

    private boolean isLocalOrLegacyStatic(String raw, String path) {
        String lower = raw.toLowerCase();
        return path.startsWith("static/")
                || lower.contains("localhost:8081")
                || lower.contains("your-domain.com");
    }

    private byte[] tryLoadBytes(String classpathLikePath) {
        // 1) classpath:/static/**（推荐）
        byte[] bytes = readClasspath(classpathLikePath);
        if (bytes != null) return bytes;

        String relFromStatic = classpathLikePath.startsWith("static/") ? classpathLikePath.substring("static/".length()) : classpathLikePath;
        Path userDir = Paths.get(System.getProperty("user.dir"));

        // 2) 后端工程目录中的 resources
        bytes = readFile(userDir.resolve("src/main/resources").resolve(classpathLikePath));
        if (bytes != null) return bytes;
        bytes = readFile(userDir.resolve("src/main/resources/static").resolve(relFromStatic));
        if (bytes != null) return bytes;
        // 兼容此前脚本同步到 static/static 的情况
        bytes = readFile(userDir.resolve("src/main/resources/static").resolve(classpathLikePath));
        if (bytes != null) return bytes;

        // 3) 从用户端 static 目录兜底读取（开发联调场景）
        bytes = readFile(userDir.resolve("../../前端/点餐系统-用户端/static").resolve(relFromStatic));
        if (bytes != null) return bytes;

        return null;
    }

    private byte[] readClasspath(String path) {
        try {
            ClassPathResource resource = new ClassPathResource(path);
            if (!resource.exists()) return null;
            return resource.getInputStream().readAllBytes();
        } catch (IOException e) {
            return null;
        }
    }

    private byte[] readFile(Path path) {
        try {
            if (!Files.exists(path) || !Files.isRegularFile(path)) return null;
            return Files.readAllBytes(path);
        } catch (IOException e) {
            return null;
        }
    }

    private String mimeType(String path) {
        String p = path.toLowerCase();
        if (p.endsWith(".jpg") || p.endsWith(".jpeg")) return "image/jpeg";
        if (p.endsWith(".gif")) return "image/gif";
        if (p.endsWith(".webp")) return "image/webp";
        return "image/png";
    }
}

