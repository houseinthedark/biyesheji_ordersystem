package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("checkin_config")
public class CheckinConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("cycle_type")
    private String cycleType; // weekly/monthly
    private String rules; // JSON
    @TableField("allow_makeup")
    private Integer allowMakeup;
    @TableField("makeup_cost")
    private Integer makeupCost;
    private LocalDateTime updatedAt;
}
