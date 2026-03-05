package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_coupon")
public class UserCoupon {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("user_id")
    private Long userId;
    @TableField("coupon_id")
    private Long couponId;
    private String status;
    @TableField("valid_start")
    private LocalDateTime validStart;
    @TableField("valid_end")
    private LocalDateTime validEnd;
    @TableField("used_at")
    private LocalDateTime usedAt;
    @TableField("order_id")
    private Long orderId;
    @TableField("created_at")
    private LocalDateTime createdAt;
}
