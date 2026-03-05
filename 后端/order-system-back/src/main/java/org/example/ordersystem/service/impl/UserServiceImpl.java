package org.example.ordersystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.ordersystem.common.exception.BusinessException;
import org.example.ordersystem.entity.BalanceLog;
import org.example.ordersystem.entity.PointsLog;
import org.example.ordersystem.entity.User;
import org.example.ordersystem.mapper.BalanceLogMapper;
import org.example.ordersystem.mapper.PointsLogMapper;
import org.example.ordersystem.mapper.UserMapper;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户Service实现
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PointsLogMapper pointsLogMapper;

    @Autowired
    private BalanceLogMapper balanceLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPoints(Long userId, Integer amount, String reason, Integer operatorType, Long operatorId, String relatedType, Long relatedId) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        int pointsBefore = user.getPoints();
        int pointsAfter = pointsBefore + amount;

        int result = baseMapper.addPoints(userId, amount);
        if (result <= 0) {
            throw new BusinessException("增加积分失败");
        }

        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setType(1);
        log.setAmount(amount);
        log.setPointsBefore(pointsBefore);
        log.setPointsAfter(pointsAfter);
        log.setReason(reason);
        log.setOperatorType(operatorType);
        log.setOperatorId(operatorId);
        log.setRelatedType(relatedType);
        log.setRelatedId(relatedId);
        log.setCreatedAt(LocalDateTime.now());
        pointsLogMapper.insert(log);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void subtractPoints(Long userId, Integer amount, String reason, Integer operatorType, Long operatorId, String relatedType, Long relatedId) {
        // 检查积分是否足够
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getPoints() < amount) {
            throw new BusinessException("积分不足");
        }

        int pointsBefore = user.getPoints();
        int pointsAfter = pointsBefore - amount;

        int result = baseMapper.subtractPoints(userId, amount);
        if (result <= 0) {
            throw new BusinessException("减少积分失败");
        }

        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setType(2);
        log.setAmount(amount);
        log.setPointsBefore(pointsBefore);
        log.setPointsAfter(pointsAfter);
        log.setReason(reason);
        log.setOperatorType(operatorType);
        log.setOperatorId(operatorId);
        log.setRelatedType(relatedType);
        log.setRelatedId(relatedId);
        log.setCreatedAt(LocalDateTime.now());
        pointsLogMapper.insert(log);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addBalance(Long userId, BigDecimal amount, String reason, Integer operatorType, Long operatorId, String relatedType, Long relatedId) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        BigDecimal balanceBefore = user.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);

        int result = baseMapper.addBalance(userId, amount);
        if (result <= 0) {
            throw new BusinessException("增加余额失败");
        }

        BalanceLog log = new BalanceLog();
        log.setUserId(userId);
        log.setType(1);
        log.setAmount(amount);
        log.setBalanceBefore(balanceBefore);
        log.setBalanceAfter(balanceAfter);
        log.setReason(reason);
        log.setOperatorType(operatorType);
        log.setOperatorId(operatorId);
        log.setRelatedType(relatedType);
        log.setRelatedId(relatedId);
        log.setCreatedAt(LocalDateTime.now());
        balanceLogMapper.insert(log);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void subtractBalance(Long userId, BigDecimal amount, String reason, Integer operatorType, Long operatorId, String relatedType, Long relatedId) {
        // 检查余额是否足够
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("余额不足");
        }
        BigDecimal balanceBefore = user.getBalance();
        BigDecimal balanceAfter = balanceBefore.subtract(amount);

        int result = baseMapper.subtractBalance(userId, amount);
        if (result <= 0) {
            throw new BusinessException("减少余额失败");
        }

        BalanceLog log = new BalanceLog();
        log.setUserId(userId);
        log.setType(2);
        log.setAmount(amount);
        log.setBalanceBefore(balanceBefore);
        log.setBalanceAfter(balanceAfter);
        log.setReason(reason);
        log.setOperatorType(operatorType);
        log.setOperatorId(operatorId);
        log.setRelatedType(relatedType);
        log.setRelatedId(relatedId);
        log.setCreatedAt(LocalDateTime.now());
        balanceLogMapper.insert(log);
    }
}
