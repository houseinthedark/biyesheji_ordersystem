package org.example.ordersystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("store_settings")
public class StoreSettings {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String logo;
    private String phone;
    private String address;
    @TableField("business_hours")
    private String businessHours;
    private String announcement;
    @TableField("online_service_enabled")
    private Integer onlineServiceEnabled;

    public void setOnlineServiceEnabled(Boolean b) {
        this.onlineServiceEnabled = b == null ? null : (b ? 1 : 0);
    }

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
