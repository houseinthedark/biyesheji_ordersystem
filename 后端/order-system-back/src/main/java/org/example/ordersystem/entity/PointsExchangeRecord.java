package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("points_exchange_record")
public class PointsExchangeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("user_id")
    private Long userId;
    @TableField("product_id")
    private Long productId;
    @TableField("product_name_snapshot")
    private String productNameSnapshot;
    @TableField("points_price")
    private Integer pointsPrice;
    @TableField("cash_price")
    private BigDecimal cashPrice;
    private String status;
    @TableField("tracking_no")
    private String trackingNo;
    @TableField("product_type")
    private String productType;
    @TableField("related_user_coupon_id")
    private Long relatedUserCouponId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
