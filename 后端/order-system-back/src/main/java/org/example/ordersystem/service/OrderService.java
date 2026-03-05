package org.example.ordersystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.ordersystem.entity.Order;

/**
 * 订单Service
 */
public interface OrderService extends IService<Order> {

    /**
     * 完成订单（包括会员升级逻辑）
     * @param orderId 订单ID
     * @param operatorId 操作人ID（管理员ID）
     */
    void completeOrder(Long orderId, Long operatorId);
}
