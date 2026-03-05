package org.example.ordersystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.ordersystem.entity.User;

/**
 * 用户Service
 */
public interface UserService extends IService<User> {

    /**
     * 增加积分（带日志记录）
     */
    void addPoints(Long userId, Integer amount, String reason, Integer operatorType, Long operatorId, String relatedType, Long relatedId);

    /**
     * 减少积分（带日志记录）
     */
    void subtractPoints(Long userId, Integer amount, String reason, Integer operatorType, Long operatorId, String relatedType, Long relatedId);

    /**
     * 增加余额（带日志记录）
     */
    void addBalance(Long userId, java.math.BigDecimal amount, String reason, Integer operatorType, Long operatorId, String relatedType, Long relatedId);

    /**
     * 减少余额（带日志记录）
     */
    void subtractBalance(Long userId, java.math.BigDecimal amount, String reason, Integer operatorType, Long operatorId, String relatedType, Long relatedId);
}
