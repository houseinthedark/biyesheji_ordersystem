package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("member_privilege")
public class MemberPrivilege {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String icon;
    private String type;
    private String description;
    @TableField("detail_text")
    private String detailText;
    @TableField("related_coupon_id")
    private Long relatedCouponId;
    @TableField("related_discount")
    private BigDecimal relatedDiscount;
    @TableField("min_level")
    private Integer minLevel;
    @TableField("claim_period")
    private String claimPeriod;
    @TableField("claim_limit")
    private Integer claimLimit;

    @TableField("is_active")
    private Integer isActive;

    public void setIsActive(Boolean b) {
        this.isActive = b == null ? null : (b ? 1 : 0);
    }

    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
