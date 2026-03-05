package org.example.ordersystem.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.entity.Order;
import org.example.ordersystem.entity.Product;
import org.example.ordersystem.entity.User;
import org.example.ordersystem.mapper.OrderMapper;
import org.example.ordersystem.mapper.ProductMapper;
import org.example.ordersystem.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 仪表盘数据统计
 */
@Service
public class DashboardService {

    private static final int LOW_STOCK_THRESHOLD = 10;

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ProductMapper productMapper;

    /**
     * 概览数据：今日/昨日营业额、订单量、新增/活跃会员、待处理事项
     */
    public Map<String, Object> getOverview() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(LocalTime.MAX);
        LocalDateTime yesterdayStart = yesterday.atStartOfDay();
        LocalDateTime yesterdayEnd = yesterday.atTime(LocalTime.MAX);

        // 今日已支付订单（paid/completed 等视为有支付）
        LambdaQueryWrapper<Order> todayWrapper = new LambdaQueryWrapper<Order>()
                .ge(Order::getPaidAt, todayStart)
                .le(Order::getPaidAt, todayEnd)
                .notIn(Order::getStatus, "cancelled");
        List<Order> todayOrdersList = orderMapper.selectList(todayWrapper);
        BigDecimal todayRevenue = todayOrdersList.stream()
                .map(Order::getPayAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int todayOrders = todayOrdersList.size();
        long dineInOrders = todayOrdersList.stream().filter(o -> "dine_in".equals(o.getType())).count();
        int deliveryOrders = todayOrders - (int) dineInOrders;

        // 昨日营业额
        LambdaQueryWrapper<Order> yesterdayWrapper = new LambdaQueryWrapper<Order>()
                .ge(Order::getPaidAt, yesterdayStart)
                .le(Order::getPaidAt, yesterdayEnd)
                .notIn(Order::getStatus, "cancelled");
        List<Order> yesterdayOrdersList = orderMapper.selectList(yesterdayWrapper);
        BigDecimal yesterdayRevenue = yesterdayOrdersList.stream()
                .map(Order::getPayAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double revenueChangeRate = 0;
        if (yesterdayRevenue.compareTo(BigDecimal.ZERO) > 0) {
            revenueChangeRate = todayRevenue.subtract(yesterdayRevenue)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(yesterdayRevenue, 1, java.math.RoundingMode.HALF_UP)
                    .doubleValue();
        } else if (todayRevenue.compareTo(BigDecimal.ZERO) > 0) {
            revenueChangeRate = 100;
        }

        // 今日新增会员
        long newMembers = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .ge(User::getCreatedAt, todayStart)
                        .le(User::getCreatedAt, todayEnd)
        );

        // 活跃会员：近7天有 last_login_at 的用户（简化：有 last_login_at 且未封禁）
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        long activeMembers = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getIsBanned, 0)
                        .ge(User::getLastLoginAt, weekAgo)
        );

        // 待处理退款：状态为 refunded 的订单数（或可扩展为“申请退款中”）
        long pendingRefunds = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().eq(Order::getStatus, "refunded")
        );

        // 库存预警：库存小于阈值的商品数
        long lowStockAlerts = productMapper.selectCount(
                new LambdaQueryWrapper<Product>()
                        .lt(Product::getStock, LOW_STOCK_THRESHOLD)
                        .gt(Product::getStock, 0)
        );

        // 差评数：无评价表时返回 0
        int newComplaints = 0;

        Map<String, Object> map = new HashMap<>();
        map.put("todayRevenue", todayRevenue.doubleValue());
        map.put("yesterdayRevenue", yesterdayRevenue.doubleValue());
        map.put("revenueChangeRate", revenueChangeRate);
        map.put("todayOrders", todayOrders);
        map.put("deliveryOrders", (int) deliveryOrders);
        map.put("dineInOrders", (int) dineInOrders);
        map.put("newMembers", (int) newMembers);
        map.put("activeMembers", (int) activeMembers);
        map.put("pendingRefunds", (int) pendingRefunds);
        map.put("lowStockAlerts", (int) lowStockAlerts);
        map.put("newComplaints", newComplaints);
        return map;
    }

    /**
     * 营业额趋势 / 订单趋势：按日汇总
     * @param range week=近7天, month=近30天
     */
    public Map<String, Object> getChartData(String range) {
        int days = "month".equalsIgnoreCase(range) ? 30 : 7;
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);

        List<String> dates = new ArrayList<>();
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            dates.add(d.getMonthValue() + "/" + d.getDayOfMonth());
        }

        double[] revenues = new double[days];
        int[] orders = new int[days];

        for (int i = 0; i < days; i++) {
            LocalDate d = startDate.plusDays(i);
            LocalDateTime dayStart = d.atStartOfDay();
            LocalDateTime dayEnd = d.atTime(LocalTime.MAX);
            LambdaQueryWrapper<Order> w = new LambdaQueryWrapper<Order>()
                    .ge(Order::getPaidAt, dayStart)
                    .le(Order::getPaidAt, dayEnd)
                    .notIn(Order::getStatus, "cancelled");
            List<Order> list = orderMapper.selectList(w);
            revenues[i] = list.stream()
                    .map(Order::getPayAmount)
                    .filter(a -> a != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .doubleValue();
            orders[i] = list.size();
        }

        Map<String, Object> map = new HashMap<>();
        map.put("dates", dates);
        map.put("revenues", revenues);
        map.put("orders", orders);
        return map;
    }
}
