package org.example.ordersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.ordersystem.common.exception.BusinessException;
import org.example.ordersystem.entity.MemberLevelConfig;
import org.example.ordersystem.entity.Order;
import org.example.ordersystem.entity.User;
import org.example.ordersystem.mapper.MemberLevelConfigMapper;
import org.example.ordersystem.mapper.OrderMapper;
import org.example.ordersystem.mapper.UserMapper;
import org.example.ordersystem.service.OrderService;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * 订单Service实现
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private MemberLevelConfigMapper memberLevelConfigMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeOrder(Long orderId, Long operatorId) {
        // 1. 查询订单
        Order order = baseMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 2. 校验订单状态（必须是preparing或delivering）
        if (!"preparing".equals(order.getStatus()) && !"delivering".equals(order.getStatus())) {
            throw new BusinessException("订单状态不正确，无法完成");
        }

        // 3. 更新订单状态
        order.setStatus("completed");
        order.setCompletedAt(LocalDateTime.now());
        baseMapper.updateById(order);

        // 4. 查询用户信息
        User user = userMapper.selectById(order.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 5. 计算奖励（经验值和积分）
        // 经验值 = 订单金额（1元=1经验）
        int expGain = order.getPayAmount().intValue();

        // 查询当前会员等级配置（若不存在则仅完成订单，不做等级与积分计算，避免前台操作报错）
        MemberLevelConfig currentLevelConfig = memberLevelConfigMapper.selectByLevel(user.getLevel());
        if (currentLevelConfig == null) {
            // 已在前面将订单状态改为 completed，这里直接返回即可
            return;
        }

        // 积分 = 订单金额 * 积分比例
        BigDecimal pointsGainDecimal = order.getPayAmount()
                .multiply(currentLevelConfig.getPointsRate())
                .setScale(0, RoundingMode.DOWN); // 向下取整
        int pointsGain = pointsGainDecimal.intValue();

        // 6. 计算新的经验值
        int newExp = user.getCurrentExp() + expGain;
        BigDecimal newTotalSpent = user.getTotalSpent().add(order.getPayAmount());

        // 7. 检查并升级会员等级
        MemberLevelConfig nextLevelConfig = memberLevelConfigMapper.selectNextLevel(user.getLevel());
        Integer newLevel = user.getLevel();
        Integer newNextLevelExp = user.getNextLevelExp();
        
        if (nextLevelConfig != null && newExp >= nextLevelConfig.getRequiredExp()) {
            // 升级到下一级
            newLevel = nextLevelConfig.getLevel();
            // 查询再下一级的配置
            MemberLevelConfig nextNextLevel = memberLevelConfigMapper.selectNextLevel(newLevel);
            if (nextNextLevel != null) {
                newNextLevelExp = nextNextLevel.getRequiredExp();
            } else {
                // 已经是最高级
                newNextLevelExp = newExp;
            }
        }

        // 8. 仅更新用户经验值、等级、累计消费（不更新积分，积分由 addPoints 单独更新）
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<User>()
                .eq(User::getId, user.getId())
                .set(User::getCurrentExp, newExp)
                .set(User::getLevel, newLevel)
                .set(User::getNextLevelExp, newNextLevelExp)
                .set(User::getTotalSpent, newTotalSpent);
        userMapper.update(null, updateWrapper);

        // 9. 记录积分并增加用户积分（带日志）
        if (pointsGain > 0) {
            userService.addPoints(
                    user.getId(),
                    pointsGain,
                    "订单完成奖励",
                    1, // 系统操作
                    null, // 系统操作无操作人ID
                    "order",
                    orderId
            );
        }
    }
}
