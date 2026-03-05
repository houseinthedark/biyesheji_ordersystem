package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员等级配置表
 */
@Data
@TableName("member_level_config")
public class MemberLevelConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer level; // 1-青铜，2-黄金，3-黑金
    private String name; // 等级名称
    private Integer requiredExp; // 所需经验值
    private BigDecimal pointsRate; // 积分比例（如0.01表示1%）
    private String cardBgImage; // 卡片背景图(base64)
    private String privileges; // 权益列表(JSON数组)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
