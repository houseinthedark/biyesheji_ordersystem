package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("campaign_participant")
public class CampaignParticipant {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("campaign_id")
    private Long campaignId;
    @TableField("user_id")
    private Long userId;
    private String status;
    @TableField("reward_points")
    private Integer rewardPoints;
    @TableField("reward_coupon_id")
    private Long rewardCouponId;
    @TableField("reward_user_coupon_id")
    private Long rewardUserCouponId;
    @TableField("reward_gift_product_id")
    private Long rewardGiftProductId;
    @TableField("reward_discount_rate")
    private BigDecimal rewardDiscountRate;
    @TableField("order_id")
    private Long orderId;
    private LocalDateTime createdAt;
}
