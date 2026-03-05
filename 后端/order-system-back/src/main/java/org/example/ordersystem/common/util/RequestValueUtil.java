package org.example.ordersystem.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

public class RequestValueUtil {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static String toStringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    public static String toJsonString(Object value) {
        if (value == null) return null;
        if (value instanceof String) return (String) value;
        try {
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return String.valueOf(value);
        }
    }

    public static Integer toInteger(Object value) {
        if (value == null) return null;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Number) return ((Number) value).intValue();
        if (value instanceof Boolean) return ((Boolean) value) ? 1 : 0;
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) return null;
        if ("true".equalsIgnoreCase(s)) return 1;
        if ("false".equalsIgnoreCase(s)) return 0;
        return Integer.parseInt(s);
    }

    public static Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Long) return (Long) value;
        if (value instanceof Number) return ((Number) value).longValue();
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) return null;
        return Long.parseLong(s);
    }

    public static BigDecimal toBigDecimal(Object value) {
        if (value == null) return null;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Number) return BigDecimal.valueOf(((Number) value).doubleValue());
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) return null;
        return new BigDecimal(s);
    }
}

