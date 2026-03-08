package org.example.ordersystem.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ordersystem.common.util.ImageStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ImageMigrationService {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private ImageStorageService imageStorageService;

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> migrateAll() {
        int scanned = 0;
        int updated = 0;
        Map<String, Integer> detail = new LinkedHashMap<>();

        updated += migrateSingleField("user", "id", "avatar", "user-avatar", detail);
        updated += migrateSingleField("admin", "id", "avatar", "admin-avatar", detail);
        updated += migrateSingleField("store_settings", "id", "logo", "store-logo", detail);
        updated += migrateSingleField("product_category", "id", "icon", "product-category", detail);
        updated += migrateSingleField("product", "id", "image", "product", detail);
        updated += migrateSingleField("order_item", "id", "product_image", "order-item", detail);
        updated += migrateSingleField("points_product", "id", "image", "points-product", detail);
        updated += migrateSingleField("campaign", "id", "cover_image", "campaign", detail);
        updated += migrateSingleField("banner", "id", "image", "banner", detail);
        updated += migrateSingleField("member_level_config", "id", "card_bg_image", "member-level", detail);
        updated += migrateSingleField("member_privilege", "id", "icon", "member-privilege", detail);
        updated += migrateSingleField("permission", "id", "icon", "permission", detail);

        updated += migrateArrayField("product", "id", "images", "product", detail);
        updated += migrateArrayField("review", "id", "images", "review", detail);
        updated += migrateArrayField("feedback", "id", "images", "feedback", detail);

        for (Integer v : detail.values()) {
            scanned += v;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("scannedRows", scanned);
        result.put("updatedRows", updated);
        result.put("detailScanned", detail);
        return result;
    }

    private int migrateSingleField(String table, String idColumn, String imageColumn, String bizType, Map<String, Integer> detail) {
        String sql = "SELECT " + idColumn + ", " + imageColumn + " FROM " + table + " WHERE " + imageColumn + " IS NOT NULL AND TRIM(" + imageColumn + ") <> ''";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
        detail.put(table + "." + imageColumn, rows.size());
        int updated = 0;
        for (Map<String, Object> row : rows) {
            Object id = row.get(idColumn);
            String raw = toStringOrNull(row.get(imageColumn));
            if (raw == null || raw.trim().isEmpty()) continue;
            String normalized = normalizePath(raw);
            String converted = imageStorageService.saveBase64ImageIfNeeded(normalized, bizType);
            if (!safeEquals(raw, converted)) {
                String updateSql = "UPDATE " + table + " SET " + imageColumn + " = ? WHERE " + idColumn + " = ?";
                updated += jdbcTemplate.update(updateSql, converted, id);
            }
        }
        return updated;
    }

    private int migrateArrayField(String table, String idColumn, String imageColumn, String bizType, Map<String, Integer> detail) {
        String sql = "SELECT " + idColumn + ", " + imageColumn + " FROM " + table + " WHERE " + imageColumn + " IS NOT NULL AND TRIM(" + imageColumn + ") <> ''";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
        detail.put(table + "." + imageColumn, rows.size());
        int updated = 0;
        for (Map<String, Object> row : rows) {
            Object id = row.get(idColumn);
            String raw = toStringOrNull(row.get(imageColumn));
            if (raw == null || raw.trim().isEmpty()) continue;
            String converted = migrateImageListString(raw, bizType);
            if (!safeEquals(raw, converted)) {
                String updateSql = "UPDATE " + table + " SET " + imageColumn + " = ? WHERE " + idColumn + " = ?";
                updated += jdbcTemplate.update(updateSql, converted, id);
            }
        }
        return updated;
    }

    private String migrateImageListString(String raw, String bizType) {
        String s = raw.trim();
        // JSON array first
        if (s.startsWith("[") && s.endsWith("]")) {
            try {
                List<String> list = OBJECT_MAPPER.readValue(s, new TypeReference<List<String>>() {});
                List<String> converted = new ArrayList<>();
                boolean changed = false;
                for (String item : list) {
                    String after = imageStorageService.saveBase64ImageIfNeeded(normalizePath(item), bizType);
                    converted.add(after);
                    if (!safeEquals(item, after)) changed = true;
                }
                if (!changed) return raw;
                return OBJECT_MAPPER.writeValueAsString(converted);
            } catch (Exception ignore) {
                // fallback to non-json mode
            }
        }

        // non-JSON: if data uri exists, treat as single item
        if (s.startsWith("data:image")) {
            return imageStorageService.saveBase64ImageIfNeeded(s, bizType);
        }

        // comma separated paths/urls
        if (s.contains(",")) {
            List<String> parts = Arrays.asList(s.split(","));
            List<String> converted = new ArrayList<>();
            boolean changed = false;
            for (String part : parts) {
                String original = part == null ? "" : part.trim();
                String after = imageStorageService.saveBase64ImageIfNeeded(normalizePath(original), bizType);
                converted.add(after);
                if (!safeEquals(original, after)) changed = true;
            }
            if (!changed) return raw;
            return String.join(",", converted);
        }

        return imageStorageService.saveBase64ImageIfNeeded(normalizePath(s), bizType);
    }

    private String normalizePath(String value) {
        if (value == null) return null;
        String s = value.trim();
        if (s.isEmpty()) return s;
        if (s.startsWith("http://") || s.startsWith("https://")) {
            try {
                URI uri = URI.create(s);
                String path = uri.getPath();
                if (path != null && !path.isEmpty()) {
                    if (path.startsWith("/static/")) return path;
                    if (path.startsWith("static/")) return "/" + path;
                    if (path.startsWith("/menu/")) return "/static" + path;
                    if (path.startsWith("menu/")) return "/static/" + path;
                }
            } catch (Exception ignore) {
                return s;
            }
        }
        if (s.startsWith("static/")) return "/" + s;
        if (s.startsWith("/menu/")) return "/static" + s;
        if (s.startsWith("menu/")) return "/static/" + s;
        return s;
    }

    private String toStringOrNull(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private boolean safeEquals(String a, String b) {
        if (a == null) return b == null;
        return a.equals(b);
    }
}
