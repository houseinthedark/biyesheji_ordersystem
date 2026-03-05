package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Order;
import org.example.ordersystem.entity.OrderItem;
import org.example.ordersystem.entity.User;
import org.example.ordersystem.mapper.OrderItemMapper;
import org.example.ordersystem.mapper.UserMapper;
import org.example.ordersystem.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
@RequireAdmin
public class OrderController {

    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private UserMapper userMapper;

    @GetMapping
    public Result<PageResult<Map<String, Object>>> getOrders(PageQuery pageQuery,
                                                             @RequestParam(required = false) String orderNo,
                                                             @RequestParam(required = false) String status,
                                                             @RequestParam(required = false) String type,
                                                             @RequestParam(required = false) String startDate,
                                                             @RequestParam(required = false) String endDate) {
        Page<Order> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<Order> w = new LambdaQueryWrapper<>();
        if (orderNo != null && !orderNo.isEmpty()) w.like(Order::getOrderNo, orderNo);
        if (status != null && !status.isEmpty()) w.eq(Order::getStatus, status);
        if (type != null && !type.isEmpty()) w.eq(Order::getType, type);
        if (startDate != null && !startDate.isEmpty()) {
            w.ge(Order::getCreatedAt, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            w.le(Order::getCreatedAt, endDate + " 23:59:59");
        }
        w.orderByDesc(Order::getCreatedAt);
        Page<Order> result = orderService.page(page, w);

        List<Map<String, Object>> list = new ArrayList<>();
        for (Order o : result.getRecords()) {
            Map<String, Object> vo = new HashMap<>();
            vo.put("id", o.getId());
            vo.put("orderNo", o.getOrderNo());
            vo.put("userId", o.getUserId());
            vo.put("type", o.getType());
            vo.put("status", o.getStatus());
            vo.put("totalAmount", o.getTotalAmount());
            vo.put("discountAmount", o.getDiscountAmount());
            vo.put("payAmount", o.getPayAmount());
            vo.put("couponId", o.getCouponId());
            vo.put("tableNo", o.getTableNo());
            vo.put("remark", o.getRemark());
            vo.put("createdAt", o.getCreatedAt());
            vo.put("paidAt", o.getPaidAt());
            vo.put("completedAt", o.getCompletedAt());
            vo.put("address", o.getAddressSnapshot());

            User user = o.getUserId() != null ? userMapper.selectById(o.getUserId()) : null;
            if (user != null) {
                vo.put("userName", user.getNickname() != null && !user.getNickname().isEmpty() ? user.getNickname() : user.getPhone());
                vo.put("userPhone", user.getPhone());
            } else {
                vo.put("userName", "");
                vo.put("userPhone", "");
            }

            List<OrderItem> items = orderItemMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getOrderId, o.getId())
            );
            vo.put("items", items);
            list.add(vo);
        }

        PageResult<Map<String, Object>> pr = new PageResult<>(list, result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize());
        return Result.success(pr);
    }

    @GetMapping("/{id}")
    public Result<Order> getOrder(@PathVariable Long id) {
        Order order = orderService.getById(id);
        if (order == null) return Result.error("订单不存在");
        return Result.success(order);
    }

    @PutMapping("/{id}/accept")
    public Result<Void> acceptOrder(@PathVariable Long id) {
        Order o = orderService.getById(id);
        if (o == null) return Result.error("订单不存在");
        o.setStatus("preparing");
        orderService.updateById(o);
        return Result.success();
    }

    @PutMapping("/{id}/reject")
    public Result<Void> rejectOrder(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Order o = orderService.getById(id);
        if (o == null) return Result.error("订单不存在");
        o.setStatus("cancelled");
        o.setCancelReason(RequestValueUtil.toStringValue(body != null ? body.get("reason") : null));
        orderService.updateById(o);
        return Result.success();
    }

    @PutMapping("/{id}/complete")
    public Result<Void> completeOrder(@PathVariable Long id, @RequestAttribute(required = false) Long userId) {
        orderService.completeOrder(id, userId != null ? userId : 0L);
        return Result.success();
    }

    @PutMapping("/{id}/refund/approve")
    public Result<Void> approveRefund(@PathVariable Long id) {
        Order o = orderService.getById(id);
        if (o == null) return Result.error("订单不存在");
        o.setStatus("refunded");
        orderService.updateById(o);
        return Result.success();
    }

    @PutMapping("/{id}/refund/reject")
    public Result<Void> rejectRefund(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Order o = orderService.getById(id);
        if (o == null) return Result.error("订单不存在");
        o.setRefundReason(RequestValueUtil.toStringValue(body != null ? body.get("reason") : null));
        orderService.updateById(o);
        return Result.success();
    }
}
