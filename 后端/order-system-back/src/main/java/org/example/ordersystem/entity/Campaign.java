package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("campaign")
public class Campaign {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String subtitle;
    @TableField("cover_image")
    private String coverImage;
    private String type;
    @TableField("start_time")
    private LocalDateTime startTime;
    @TableField("end_time")
    private LocalDateTime endTime;
    private String rules;
    private String reward;
    @TableField("target_scope")
    private String targetScope;
    @TableField("target_ids")
    private String targetIds;
    private String tag;
    private Integer sort;
    private Integer isActive;
    @TableField("participant_count")
    private Integer participantCount;
    @TableField("page_views")
    private Integer pageViews;
    @TableField("per_user_limit")
    private Integer perUserLimit;
    @TableField("max_participants")
    private Integer maxParticipants;
    @TableField("min_spend")
    private java.math.BigDecimal minSpend;
    @TableField("fulfill_mode")
    private String fulfillMode;
    @TableField("rule_description")
    private String ruleDescription;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
