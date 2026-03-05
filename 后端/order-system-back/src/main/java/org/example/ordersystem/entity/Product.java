package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品表
 */
@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long categoryId;
    private String name;
    private String image; // base64
    private String images; // JSON数组，base64
    private String description;
    private BigDecimal originalPrice;
    private BigDecimal currentPrice;
    private String specs; // JSON数组
    private String extras; // JSON数组
    private Integer stock;
    private Integer sales;
    private Integer version; // 版本号（乐观锁）
    private Integer isActive; // 0-否，1-是
    private Integer sort;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
