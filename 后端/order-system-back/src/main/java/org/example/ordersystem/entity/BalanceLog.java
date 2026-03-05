package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 余额操作日志表
 */
@Data
@TableName("balance_log")
public class BalanceLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer type; // 1-充值，2-消费，3-退款，4-调整
    private BigDecimal amount;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private String reason;
    private Integer operatorType; // 1-系统，2-管理员
    private Long operatorId;
    private String relatedType; // order, recharge等
    private Long relatedId;
    private LocalDateTime createdAt;
}
