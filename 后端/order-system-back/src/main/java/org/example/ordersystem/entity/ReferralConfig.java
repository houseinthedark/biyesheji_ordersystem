package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("referral_config")
public class ReferralConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("inviter_reward_type")
    private String inviterRewardType;
    @TableField("inviter_reward_value")
    private Integer inviterRewardValue;
    @TableField("inviter_reward_coupon_id")
    private Long inviterRewardCouponId;
    @TableField("invitee_reward_coupon_ids")
    private String inviteeRewardCouponIds;
    private Integer isActive;
    private LocalDateTime updatedAt;
}
