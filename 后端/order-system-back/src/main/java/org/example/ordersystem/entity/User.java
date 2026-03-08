package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户表
 */
@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String phone;
    private String nickname;
    private String avatar; // 头像(base64)
    private Integer gender; // 0-未知，1-男，2-女
    private LocalDate birthday;
    private Integer level; // 1-青铜，2-黄金，3-黑金
    private Integer currentExp;
    private Integer nextLevelExp;

    @TableField(exist = false)
    private String levelName;
    private Integer points;
    private BigDecimal balance;
    private BigDecimal totalRecharge;
    private BigDecimal totalSpent;
    @TableField("consecutive_checkin_days")
    private Integer consecutiveCheckinDays;
    @TableField("wheel_free_spins")
    private Integer wheelFreeSpins;
    private Integer noPasswordPay; // 免密支付：0-未开通，1-已开启
    private Integer isBanned; // 0-否，1-是
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
