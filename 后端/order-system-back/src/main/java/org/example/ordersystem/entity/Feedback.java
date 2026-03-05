package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("feedback")
public class Feedback {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer type;
    private String content;
    private String images;
    private String contact;
    private String reply;
    private Integer rewardPoints;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
