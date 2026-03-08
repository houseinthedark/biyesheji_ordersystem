package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分商城商品表
 */
@Data
@TableName("points_product")
public class PointsProduct {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String image; // base64
    private String type; // coupon-虚拟券，physical-实物
    private Long relatedCouponId;
    private Long relatedProductId;
    private Integer pointsPrice;
    private BigDecimal cashPrice;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer limitPerUser;
    private Integer version; // 版本号（乐观锁）
    private Integer isActive; // 0-否，1-是
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
