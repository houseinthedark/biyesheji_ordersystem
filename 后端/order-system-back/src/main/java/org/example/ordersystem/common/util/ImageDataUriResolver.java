package org.example.ordersystem.common.util;

import org.springframework.stereotype.Component;

import java.net.URI;

@Component
public class ImageDataUriResolver {
    // 历史脚本里使用的透明 1x1 占位图
    private static final String LEGACY_TRANSPARENT_DATA_URI =
            "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7dR4QAAAAASUVORK5CYII=";
    private static final String DEFAULT_REAL_IMAGE_PATH = "/static/menu/menulist/gbyd.png";
    private static final String DEFAULT_USER_AVATAR_PATH = "/static/avatar/default-user.svg";
    private static final String DEFAULT_ADMIN_AVATAR_PATH = "/static/avatar/default-admin.svg";
    private static final String DEFAULT_USER_AVATAR_DATA_URI =
            "data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 120 120'><defs><linearGradient id='g1' x1='0' y1='0' x2='1' y2='1'><stop offset='0%25' stop-color='%237aa2ff'/><stop offset='100%25' stop-color='%235b7cff'/></linearGradient></defs><rect width='120' height='120' rx='60' fill='url(%23g1)'/><circle cx='60' cy='46' r='20' fill='%23fff'/><path d='M24 100c5-20 18-30 36-30s31 10 36 30' fill='%23fff'/></svg>";
    private static final String DEFAULT_ADMIN_AVATAR_DATA_URI =
            "data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 120 120'><defs><linearGradient id='g2' x1='0' y1='0' x2='1' y2='1'><stop offset='0%25' stop-color='%23ffb36b'/><stop offset='100%25' stop-color='%23ff8b5f'/></linearGradient></defs><rect width='120' height='120' rx='60' fill='url(%23g2)'/><circle cx='60' cy='46' r='20' fill='%23fff'/><path d='M24 100c5-20 18-30 36-30s31 10 36 30' fill='%23fff'/><path d='M60 12l6 12 14 2-10 10 2 14-12-7-12 7 2-14-10-10 14-2z' fill='%23fff'/></svg>";

    public String normalize(String raw) {
        return normalize(raw, DEFAULT_REAL_IMAGE_PATH);
    }

    public String normalize(String raw, String defaultPath) {
        String fallbackPath = ensureLeadingSlash(
                (defaultPath == null || defaultPath.trim().isEmpty()) ? DEFAULT_REAL_IMAGE_PATH : defaultPath.trim()
        );
        String value = raw == null ? "" : raw.trim();
        if (value.isEmpty()) {
            return fallbackPath;
        }
        if (DEFAULT_USER_AVATAR_PATH.equals(value) || "static/avatar/default-user.svg".equals(value)) {
            return DEFAULT_USER_AVATAR_DATA_URI;
        }
        if (DEFAULT_ADMIN_AVATAR_PATH.equals(value) || "static/avatar/default-admin.svg".equals(value)) {
            return DEFAULT_ADMIN_AVATAR_DATA_URI;
        }

        // 保留已有 data:image；但旧占位图替换为真实静态路径
        if (value.startsWith("data:image")) {
            if (LEGACY_TRANSPARENT_DATA_URI.equals(value) || (value.startsWith("data:image/svg+xml") && value.contains("NO IMAGE"))) {
                return fallbackPath;
            }
            return value;
        }
        // 原始 base64 兼容处理
        if (isLikelyBase64(value)) {
            return "data:image/png;base64," + value;
        }

        if (value.startsWith("/static/")) return value;
        if (value.startsWith("static/")) return "/" + value;
        if (value.startsWith("/menu/")) return "/static" + value;
        if (value.startsWith("menu/")) return "/static/" + value;

        if (value.startsWith("http://") || value.startsWith("https://")) {
            if (value.toLowerCase().contains("your-domain.com")) {
                String converted = toStaticPath(value);
                return converted == null ? fallbackPath : converted;
            }
            return value;
        }
        return value;
    }

    private boolean isLikelyBase64(String value) {
        return value.length() > 80 && value.matches("^[A-Za-z0-9+/=]+$");
    }

    private String ensureLeadingSlash(String path) {
        return path.startsWith("/") ? path : "/" + path;
    }

    private String toStaticPath(String url) {
        try {
            URI uri = URI.create(url);
            String p = uri.getPath();
            if (p == null || p.trim().isEmpty()) return null;
            String path = p.trim();
            if (path.startsWith("/static/")) return path;
            if (path.startsWith("static/")) return "/" + path;
            if (path.startsWith("/menu/")) return "/static" + path;
            if (path.startsWith("menu/")) return "/static/" + path;
            return path;
        } catch (Exception ignore) {
            return null;
        }
    }
}

