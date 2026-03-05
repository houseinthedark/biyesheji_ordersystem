package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 储值规则
 */
@Data
@TableName("recharge_package")
public class RechargePackage {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("pay_amount")
    private BigDecimal payAmount;
    @TableField("actual_amount")
    private BigDecimal actualAmount;
    @TableField("gift_amount")
    private BigDecimal giftAmount;
    private String tag;
    @TableField("is_active")
    private Integer isActive;

    public void setIsActive(Boolean b) {
        this.isActive = b == null ? null : (b ? 1 : 0);
    }

    private Integer sort;
    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
