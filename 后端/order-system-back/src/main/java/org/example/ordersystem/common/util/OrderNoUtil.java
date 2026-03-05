package org.example.ordersystem.common.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 订单号生成工具类
 */
public class OrderNoUtil {

    /**
     * 使用雪花算法生成订单号（推荐）
     * 优点：全局唯一、有序、高性能
     * 
     * @return 订单号（纯数字，19位）
     */
    public static String generateBySnowflake() {
        // Hutool的雪花算法，默认workerId=1, datacenterId=1
        // 如果需要分布式部署，可以通过配置文件设置不同的workerId和datacenterId
        return String.valueOf(IdUtil.getSnowflake(1, 1).nextId());
    }

    /**
     * 使用时间戳+用户ID+随机数生成订单号
     * 格式：yyyyMMddHHmmss + 用户ID后6位 + 4位随机数
     * 优点：可读性强，包含时间信息
     * 
     * @param userId 用户ID
     * @return 订单号（24位字符串）
     */
    public static String generateByTimestamp(Long userId) {
        // 时间戳：14位（yyyyMMddHHmmss）
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        
        // 用户ID后6位（不足6位前面补0）
        String userIdStr = String.format("%06d", userId % 1000000);
        
        // 4位随机数
        String random = String.format("%04d", RandomUtil.randomInt(0, 10000));
        
        return timestamp + userIdStr + random;
    }

    /**
     * 生成订单号（默认使用雪花算法）
     * 
     * @param userId 用户ID（可选，如果使用时间戳方式）
     * @return 订单号
     */
    public static String generate(Long userId) {
        // 默认使用雪花算法
        return generateBySnowflake();
    }

    /**
     * 生成订单号（不需要用户ID）
     * 
     * @return 订单号
     */
    public static String generate() {
        return generateBySnowflake();
    }
}
