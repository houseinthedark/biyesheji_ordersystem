package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单表（表名 orders，避免 MySQL 保留字 order）
 */
@Data
@TableName("orders")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private String type;       // dine_in / takeaway / delivery
    private String status;     // pending / paid / preparing / delivering / completed / cancelled / refunded
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private Long userCouponId;  // 使用的用户优惠券ID
    private Long couponId; // 使用的优惠券模板ID（冗余字段）
    private String addressSnapshot; // 收货地址快照
    private String tableNo;
    private Integer peopleCount;   // 堂食用餐人数
    private String deliveryTime;   // 期望配送时间
    private String payMethod;      // wallet / wechat 等
    private String payTransactionId;
    private String cancelReason;
    private String refundReason;
    private String remark;
    private Long campaignId;
    private String campaignRewardSnapshot;
    private LocalDateTime paidAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
