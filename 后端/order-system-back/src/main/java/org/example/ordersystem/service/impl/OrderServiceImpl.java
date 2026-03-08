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

        // 5. 计算经验值增长（1元=1经验）
        int expGain = order.getPayAmount().intValue();
        int oldExp = user.getCurrentExp() != null ? user.getCurrentExp() : 0;
        int newExp = oldExp + expGain;
        BigDecimal newTotalSpent = user.getTotalSpent().add(order.getPayAmount());

        // 6. 根据固定阈值计算等级：>=1→Lv1, >=500→Lv2, >=1000→Lv3
        int newLevel = newExp >= 1000 ? 3 : newExp >= 500 ? 2 : newExp >= 1 ? 1 : 0;

        // 7. 计算积分（查询当前等级配置获取积分比例）
        MemberLevelConfig currentLevelConfig = memberLevelConfigMapper.selectByLevel(newLevel > 0 ? newLevel : 1);
        int pointsGain = 0;
        if (currentLevelConfig != null && currentLevelConfig.getPointsRate() != null) {
            pointsGain = order.getPayAmount()
                    .multiply(currentLevelConfig.getPointsRate())
                    .setScale(0, RoundingMode.DOWN).intValue();
        }

        // 8. 更新用户经验值、等级、累计消费
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<User>()
                .eq(User::getId, user.getId())
                .set(User::getCurrentExp, newExp)
                .set(User::getLevel, newLevel)
                .set(User::getNextLevelExp, 1000)
                .set(User::getTotalSpent, newTotalSpent);
        userMapper.update(null, updateWrapper);

        // 9. 记录积分并增加用户积分
        if (pointsGain > 0) {
            userService.addPoints(
                    user.getId(),
                    pointsGain,
                    "订单完成奖励",
                    1,
                    null,
                    "order",
                    orderId
            );
        }
    }
}
