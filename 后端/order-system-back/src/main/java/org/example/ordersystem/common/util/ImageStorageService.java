package org.example.ordersystem.common.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class ImageStorageService {
    private static final Pattern RAW_BASE64_PATTERN = Pattern.compile("^[A-Za-z0-9+/=\\r\\n]+$");
    private static final DateTimeFormatter DATE_DIR_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Value("${app.static-root-dir:}")
    private String staticRootDir;

    public String saveBase64ImageIfNeeded(String raw, String bizType) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty()) {
            return value;
        }
        if (value.startsWith("/static/") || value.startsWith("http://") || value.startsWith("https://")) {
            return value;
        }
        if (value.startsWith("static/")) {
            return "/" + value;
        }

        if (value.startsWith("data:image")) {
            return saveDataUri(value, bizType);
        }
        if (isRawBase64(value)) {
            return saveRawBase64(value, bizType, "png");
        }
        return value;
    }

    private String saveDataUri(String dataUri, String bizType) {
        int commaIdx = dataUri.indexOf(',');
        if (commaIdx < 0) {
            return dataUri;
        }
        String meta = dataUri.substring(0, commaIdx);
        String base64 = dataUri.substring(commaIdx + 1).trim();
        if (!meta.contains(";base64") || base64.isEmpty()) {
            return dataUri;
        }
        String mime = "image/png";
        int slash = meta.indexOf('/');
        int semicolon = meta.indexOf(';');
        if (slash > 0 && semicolon > slash) {
            mime = meta.substring(meta.indexOf(':') + 1, semicolon).toLowerCase(Locale.ROOT);
        }
        String ext = extByMime(mime);
        return writeBase64ToFile(base64, bizType, ext);
    }

    private String saveRawBase64(String rawBase64, String bizType, String ext) {
        return writeBase64ToFile(rawBase64, bizType, ext);
    }

    private String writeBase64ToFile(String base64, String bizType, String ext) {
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(base64.replaceAll("\\s+", ""));
        } catch (IllegalArgumentException e) {
            return base64;
        }
        String safeBiz = sanitizeBiz(bizType);
        String dateDir = LocalDate.now().format(DATE_DIR_FORMATTER);
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;

        Path root = resolveStaticRootDir();
        Path rel = Paths.get("uploads", safeBiz, dateDir, fileName);
        Path abs = root.resolve(rel);
        try {
            Files.createDirectories(abs.getParent());
            Files.write(abs, bytes);
        } catch (IOException e) {
            throw new RuntimeException("图片保存失败", e);
        }
        return "/static/" + rel.toString().replace('\\', '/');
    }

    private Path resolveStaticRootDir() {
        if (staticRootDir != null && !staticRootDir.trim().isEmpty()) {
            return Paths.get(staticRootDir.trim()).toAbsolutePath().normalize();
        }
        return Paths.get(System.getProperty("user.dir"), "static").toAbsolutePath().normalize();
    }

    private boolean isRawBase64(String value) {
        return value.length() > 80 && RAW_BASE64_PATTERN.matcher(value).matches();
    }

    private String sanitizeBiz(String bizType) {
        if (bizType == null || bizType.trim().isEmpty()) {
            return "common";
        }
        return bizType.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "-");
    }

    private String extByMime(String mime) {
        if (mime == null) return "png";
        String m = mime.toLowerCase(Locale.ROOT);
        if (m.contains("jpeg") || m.contains("jpg")) return "jpg";
        if (m.contains("gif")) return "gif";
        if (m.contains("webp")) return "webp";
        if (m.contains("svg")) return "svg";
        return "png";
    }
}
