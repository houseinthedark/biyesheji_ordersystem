package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会员任务
 */
@Data
@TableName("member_task")
public class MemberTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String type; // profile / invite / daily_order / share / review
    @TableField("reward_points")
    private Integer rewardPoints;
    @TableField("jump_url")
    private String jumpUrl;
    private String description;
    @TableField("is_active")
    private Integer isActive;

    public void setIsActive(Boolean b) {
        this.isActive = b == null ? null : (b ? 1 : 0);
    }

    @TableField("daily_limit")
    private Integer dailyLimit;
    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
