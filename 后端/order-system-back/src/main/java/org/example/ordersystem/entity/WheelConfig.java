package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wheel_config")
public class WheelConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String sectors;
    @TableField("free_spins")
    private Integer freeSpins;
    @TableField("cost_per_spin")
    private Integer costPerSpin;
    @TableField("show_fake_winners")
    private Integer showFakeWinners;
    private LocalDateTime updatedAt;
}
