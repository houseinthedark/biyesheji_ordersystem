package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分操作日志表
 */
@Data
@TableName("points_log")
public class PointsLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer type; // 1-增加，2-减少
    private Integer amount;
    private Integer pointsBefore;
    private Integer pointsAfter;
    private String reason;
    private Integer operatorType; // 1-系统，2-管理员
    private Long operatorId;
    private String relatedType; // order, checkin, task等
    private Long relatedId;
    private LocalDateTime createdAt;
}
