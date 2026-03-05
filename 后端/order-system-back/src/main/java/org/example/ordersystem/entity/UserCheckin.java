package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("user_checkin")
public class UserCheckin {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("user_id")
    private Long userId;
    @TableField("checkin_date")
    private LocalDate checkinDate;
    @TableField("reward_points")
    private Integer rewardPoints;
    @TableField("reward_coupon_id")
    private Long rewardCouponId;
    @TableField("is_makeup")
    private Integer isMakeup;
    @TableField("created_at")
    private LocalDateTime createdAt;
}
