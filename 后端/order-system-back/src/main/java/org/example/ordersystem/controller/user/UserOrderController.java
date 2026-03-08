package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.*;
import org.example.ordersystem.mapper.*;
import org.example.ordersystem.service.CampaignService;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;
    @Autowired
    private ReviewMapper reviewMapper;
    @Autowired
    private UserCouponMapper userCouponMapper;
    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private CampaignService campaignService;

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
            List<OrderItem> orderItems = itemsMap.getOrDefault(o.getId(), new ArrayList<>());
            vo.put("itemCount", orderItems.size());
            if (!orderItems.isEmpty()) {
                OrderItem first = orderItems.get(0);
                vo.put("firstItemName", first.getProductName());
                vo.put("firstItemImage", imageDataUriResolver.normalize(
                        menuImagePathResolver.resolveProductImage(first.getProductName(), first.getProductImage()),
                        menuImagePathResolver.defaultProductImage()
                ));
            } else {
                vo.put("firstItemName", null);
                vo.put("firstItemImage", null);
            }
            list.add(vo);
        }

        return Result.success(new PageResult<>(list, result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize()));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getOrder(@RequestAttribute Long userId, @PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) return Result.error("订单不存在");
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id));
        for (OrderItem it : items) {
            it.setProductImage(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolveProductImage(it.getProductName(), it.getProductImage()),
                    menuImagePathResolver.defaultProductImage()
            ));
        }
        boolean hasReviewed = reviewMapper.selectCount(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getOrderId, id)
                        .eq(Review::getUserId, userId)) > 0;
        Map<String, Object> map = new HashMap<>();
        map.put("order", order);
        map.put("items", items);
        map.put("hasReviewed", hasReviewed);
        return Result.success(map);
    }

    @PutMapping("/{id}/cancel")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> cancelOrder(@RequestAttribute Long userId, @PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) return Result.error("订单不存在");
        if (!"pending".equals(order.getStatus())) return Result.error("仅待支付订单可取消");
        order.setStatus("cancelled");
        order.setCancelReason(RequestValueUtil.toStringValue(body != null ? body.get("reason") : "用户取消"));
        orderMapper.updateById(order);
        return Result.success();
    }

    @PutMapping("/{id}/pay")
    @Transactional(rollbackFor = Exception.class)
    public Result<Order> payOrder(@RequestAttribute Long userId, @PathVariable Long id, @RequestBody Map<String, Object> body) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) return Result.error("订单不存在");
        if (!"pending".equals(order.getStatus())) return Result.error("订单状态不可支付");

        String payMethod = RequestValueUtil.toStringValue(body != null ? body.get("payMethod") : null);
        if (payMethod == null || payMethod.isEmpty()) payMethod = "wallet";

        if ("wallet".equals(payMethod)) {
            User user = userService.getById(userId);
            if (user == null) return Result.error("用户不存在");
            if (user.getBalance().compareTo(order.getPayAmount()) < 0) return Result.error("余额不足");
            userService.subtractBalance(userId, order.getPayAmount(), "订单支付", 1, userId, "order", order.getId());
            order.setPayMethod("wallet");
            order.setPayTransactionId("WALLET" + System.currentTimeMillis() + (int) (Math.random() * 1000));
        } else if ("wechat".equals(payMethod) || "alipay".equals(payMethod) || "unionpay".equals(payMethod)) {
            order.setPayMethod(payMethod);
            String txPrefix = "wechat".equals(payMethod) ? "WX" : ("alipay".equals(payMethod) ? "ALI" : "UNION");
            order.setPayTransactionId(txPrefix + System.currentTimeMillis() + (int) (Math.random() * 1000));
        } else {
            return Result.error("不支持的支付方式");
        }

        order.setStatus("paid");
        order.setPaidAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success(order);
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
            oi.setProductImage(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolveProductImage(p.getName(), p.getImage()),
                    menuImagePathResolver.defaultProductImage()
            ));
            oi.setQuantity(qty);
            oi.setPrice(price);
            orderItems.add(oi);
        }

        BigDecimal discountAmount = BigDecimal.ZERO;
        Long userCouponId = RequestValueUtil.toLong(body.get("userCouponId"));
        Long couponTemplateId = null;
        if (userCouponId != null) {
            UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
            if (userCoupon == null || !userCoupon.getUserId().equals(userId)) {
                return Result.error("优惠券不存在");
            }
            if (!"unused".equals(userCoupon.getStatus())) {
                return Result.error("优惠券已使用或已过期");
            }
            LocalDateTime now = LocalDateTime.now();
            if (userCoupon.getValidEnd() != null && userCoupon.getValidEnd().isBefore(now)) {
                return Result.error("优惠券已过期");
            }
            if (userCoupon.getValidStart() != null && userCoupon.getValidStart().isAfter(now)) {
                return Result.error("优惠券尚未生效");
            }
            Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
            if (coupon != null) {
                couponTemplateId = coupon.getId();
                if (coupon.getMinSpend() != null && totalAmount.compareTo(coupon.getMinSpend()) < 0) {
                    return Result.error("订单金额未达到优惠券最低消费要求");
                }
                discountAmount = calcCouponDiscount(coupon, totalAmount);
            }
        }
        BigDecimal payAmount = totalAmount.subtract(discountAmount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) payAmount = BigDecimal.ZERO;

        String orderNo = "ORD" + System.currentTimeMillis() + (int) (Math.random() * 1000);
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setType(type);
        order.setStatus("pending");
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(payAmount);
        order.setUserCouponId(userCouponId);
        order.setCouponId(couponTemplateId);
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
        if (payMethod == null || payMethod.isEmpty()) {
            payMethod = "wallet";
        }
        Long campaignId = RequestValueUtil.toLong(body.get("campaignId"));
        List<Long> productIdList = new ArrayList<>();
        for (OrderItem oi : orderItems) {
            productIdList.add(oi.getProductId());
        }
        if ("wallet".equals(payMethod)) {
            User user = userService.getById(userId);
            if (user.getBalance().compareTo(order.getPayAmount()) < 0) return Result.error("余额不足");
            userService.subtractBalance(userId, order.getPayAmount(), "订单支付", 1, userId, "order", order.getId());
            order.setPayMethod("wallet");
            order.setPayTransactionId("WALLET" + System.currentTimeMillis() + (int) (Math.random() * 1000));
            order.setStatus("paid");
            order.setPaidAt(LocalDateTime.now());
            markCouponUsed(userCouponId, order.getId());
            fulfillCampaignIfPresent(userId, campaignId, order, productIdList);
            orderMapper.updateById(order);
        } else if ("wechat".equals(payMethod) || "alipay".equals(payMethod) || "unionpay".equals(payMethod)) {
            order.setPayMethod(payMethod);
            String txPrefix = "wechat".equals(payMethod) ? "WX" : ("alipay".equals(payMethod) ? "ALI" : "UNION");
            order.setPayTransactionId(txPrefix + System.currentTimeMillis() + (int) (Math.random() * 1000));
            order.setStatus("paid");
            order.setPaidAt(LocalDateTime.now());
            markCouponUsed(userCouponId, order.getId());
            fulfillCampaignIfPresent(userId, campaignId, order, productIdList);
            orderMapper.updateById(order);
        }
        return Result.success(order);
    }

    private void fulfillCampaignIfPresent(Long userId, Long campaignId, Order order, List<Long> productIdList) {
        if (campaignId == null) return;
        try {
            String snapshot = campaignService.fulfillOrderCampaign(
                    // 活动门槛按用券后应付金额校验
                    userId, campaignId, order.getId(), productIdList, order.getPayAmount());
            if (snapshot != null) {
                order.setCampaignId(campaignId);
                order.setCampaignRewardSnapshot(snapshot);
            }
        } catch (Exception ignore) {
        }
    }

    private void markCouponUsed(Long userCouponId, Long orderId) {
        if (userCouponId == null) return;
        UserCoupon uc = userCouponMapper.selectById(userCouponId);
        if (uc == null || !"unused".equals(uc.getStatus())) return;
        uc.setStatus("used");
        uc.setUsedAt(LocalDateTime.now());
        uc.setOrderId(orderId);
        userCouponMapper.updateById(uc);
        // 优惠券模板已用数量 +1（仅真正核销时变化）
        Coupon coupon = couponMapper.selectById(uc.getCouponId());
        if (coupon != null) {
            Integer version = coupon.getVersion() != null ? coupon.getVersion() : 0;
            couponMapper.useCouponWithVersion(coupon.getId(), version);
        }
    }

    private BigDecimal calcCouponDiscount(Coupon coupon, BigDecimal orderAmount) {
        if (orderAmount == null || coupon == null) return BigDecimal.ZERO;
        int type = coupon.getType() != null ? coupon.getType() : 1;
        BigDecimal value = coupon.getValue() != null ? coupon.getValue() : BigDecimal.ZERO;
        switch (type) {
            case 1:
                return value.min(orderAmount);
            case 2:
                BigDecimal rate = BigDecimal.TEN.subtract(value).divide(BigDecimal.TEN, 4, RoundingMode.HALF_UP);
                if (rate.compareTo(BigDecimal.ZERO) < 0) rate = BigDecimal.ZERO;
                return orderAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            case 3:
                return value;
            default:
                return BigDecimal.ZERO;
        }
    }
}
