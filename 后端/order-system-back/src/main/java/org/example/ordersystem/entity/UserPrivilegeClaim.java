package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_privilege_claim")
public class UserPrivilegeClaim {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("user_id")
    private Long userId;
    @TableField("privilege_id")
    private Long privilegeId;
    @TableField("user_coupon_id")
    private Long userCouponId;
    @TableField("claimed_at")
    private LocalDateTime claimedAt;
}
