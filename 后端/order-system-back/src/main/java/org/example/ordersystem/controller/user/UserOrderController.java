package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.*;
import org.example.ordersystem.mapper.*;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user/orders")
@RequireUser
public class UserOrderController {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private UserAddressMapper userAddressMapper;
    @Autowired
    private UserService userService;

    @GetMapping
    public Result<PageResult<Map<String, Object>>> myOrders(PageQuery pageQuery,
                                                           @RequestAttribute Long userId,
                                                           @RequestParam(required = false) String status) {
        Page<Order> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<Order> w = new LambdaQueryWrapper<>();
        w.eq(Order::getUserId, userId);
        if (status != null && !status.isEmpty()) w.eq(Order::getStatus, status);
        w.orderByDesc(Order::getCreatedAt);
        Page<Order> result = orderMapper.selectPage(page, w);

        List<Order> orders = result.getRecords();
        List<Map<String, Object>> list = new ArrayList<>();
        if (orders == null || orders.isEmpty()) {
            return Result.success(new PageResult<>(list, result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize()));
        }

        // 批量查询订单商品，避免 N+1
        List<Long> orderIds = new ArrayList<>();
        for (Order o : orders) {
            if (o != null && o.getId() != null) orderIds.add(o.getId());
        }
        Map<Long, List<OrderItem>> itemsMap = new HashMap<>();
        if (!orderIds.isEmpty()) {
            List<OrderItem> allItems = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderId, orderIds).orderByAsc(OrderItem::getId));
            for (OrderItem it : allItems) {
                if (it == null || it.getOrderId() == null) continue;
                itemsMap.computeIfAbsent(it.getOrderId(), k -> new ArrayList<>()).add(it);
            }
        }

        for (Order o : orders) {
            if (o == null) continue;
            Map<String, Object> vo = new HashMap<>();
            vo.put("id", o.getId());
            vo.put("orderNo", o.getOrderNo());
            vo.put("userId", o.getUserId());
            vo.put("type", o.getType());
            vo.put("status", o.getStatus());
            vo.put("totalAmount", o.getTotalAmount());
            vo.put("discountAmount", o.getDiscountAmount());
            vo.put("payAmount", o.getPayAmount());
            vo.put("addressSnapshot", o.getAddressSnapshot());
            vo.put("tableNo", o.getTableNo());
            vo.put("createdAt", o.getCreatedAt());
            vo.put("paidAt", o.getPaidAt());
            vo.put("completedAt", o.getCompletedAt());
            vo.put("items", itemsMap.getOrDefault(o.getId(), new ArrayList<>()));
            list.add(vo);
        }

        return Result.success(new PageResult<>(list, result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize()));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getOrder(@RequestAttribute Long userId, @PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) return Result.error("订单不存在");
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id));
        Map<String, Object> map = new HashMap<>();
        map.put("order", order);
        map.put("items", items);
        return Result.success(map);
    }

    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public Result<Order> createOrder(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        String type = RequestValueUtil.toStringValue(body.get("type"));
        if (type == null || type.isEmpty()) type = "delivery";
        Object itemsObj = body.get("items");
        if (!(itemsObj instanceof List)) return Result.error("订单商品不能为空");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) itemsObj;
        if (items == null || items.isEmpty()) return Result.error("订单商品不能为空");
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (Map<String, Object> it : items) {
            Long productId = RequestValueUtil.toLong(it.get("productId"));
            Integer qtyVal = RequestValueUtil.toInteger(it.get("quantity"));
            int qty = qtyVal == null ? 1 : qtyVal;
            if (productId == null || qty <= 0) return Result.error("订单商品参数不合法");
            Product p = productMapper.selectById(productId);
            if (p == null || (p.getIsActive() != null && p.getIsActive() == 0)) return Result.error("商品不存在或已下架");
            BigDecimal price = p.getCurrentPrice() != null ? p.getCurrentPrice() : p.getOriginalPrice();
            totalAmount = totalAmount.add(price.multiply(BigDecimal.valueOf(qty)));
            OrderItem oi = new OrderItem();
            oi.setProductId(productId);
            oi.setProductName(p.getName());
            oi.setProductImage(p.getImage());
            oi.setQuantity(qty);
            oi.setPrice(price);
            orderItems.add(oi);
        }
        String orderNo = "ORD" + System.currentTimeMillis() + (int) (Math.random() * 1000);
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setType(type);
        order.setStatus("pending");
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayAmount(totalAmount);
        order.setRemark(RequestValueUtil.toStringValue(body.get("remark")));
        if ("delivery".equals(type) && body.get("addressId") != null) {
            Long addressId = RequestValueUtil.toLong(body.get("addressId"));
            UserAddress addr = addressId == null ? null : userAddressMapper.selectById(addressId);
            if (addr != null && addr.getUserId().equals(userId)) {
                order.setAddressSnapshot(addr.getProvince() + addr.getCity() + addr.getDistrict() + addr.getAddress());
            }
        }
        if (body.get("deliveryTime") != null) order.setDeliveryTime(RequestValueUtil.toStringValue(body.get("deliveryTime")));
        if (body.get("tableNo") != null) order.setTableNo(RequestValueUtil.toStringValue(body.get("tableNo")));
        if (body.get("peopleCount") != null) {
            Integer peopleCount = RequestValueUtil.toInteger(body.get("peopleCount"));
            if (peopleCount != null) order.setPeopleCount(peopleCount);
        }
        orderMapper.insert(order);
        for (OrderItem oi : orderItems) {
            oi.setOrderId(order.getId());
            oi.setId(null);
            orderItemMapper.insert(oi);
        }
        String payMethod = RequestValueUtil.toStringValue(body.get("payMethod"));
        if ("wallet".equals(payMethod)) {
            User user = userService.getById(userId);
            if (user.getBalance().compareTo(order.getPayAmount()) < 0) return Result.error("余额不足");
            userService.subtractBalance(userId, order.getPayAmount(), "订单支付", 1, userId, "order", order.getId());
            order.setPayMethod("wallet");
            order.setStatus("paid");
            order.setPaidAt(LocalDateTime.now());
            orderMapper.updateById(order);
        }
        return Result.success(order);
    }
}
