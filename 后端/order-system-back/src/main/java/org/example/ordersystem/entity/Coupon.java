package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 优惠券表
 */
@Data
@TableName("coupon")
public class Coupon {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer type; // 1-满减，2-折扣，3-免配送费
    private BigDecimal value;
    private BigDecimal minSpend;
    private Integer validType; // 1-天数，2-日期范围
    private Integer validDays;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalCount;
    private Integer claimedCount;
    private Integer usedCount;
    private Integer limitPerUser;
    private String channels; // JSON数组
    private Integer version; // 版本号（乐观锁）
    private Integer isActive; // 0-否，1-是
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
