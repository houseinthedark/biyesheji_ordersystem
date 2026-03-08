package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.entity.*;
import org.example.ordersystem.mapper.*;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/user/points-products")
@RequireUser
public class UserPointsExchangeController {

    @Autowired
    private PointsProductMapper pointsProductMapper;
    @Autowired
    private PointsExchangeRecordMapper exchangeRecordMapper;
    @Autowired
    private UserCouponMapper userCouponMapper;
    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private UserService userService;

    @PostMapping("/{id}/exchange")
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> exchange(@RequestAttribute Long userId, @PathVariable Long id) {
        PointsProduct product = pointsProductMapper.selectById(id);
        if (product == null || (product.getIsActive() != null && product.getIsActive() == 0)) {
            return Result.error("商品不存在或已下架");
        }
        if (product.getStock() != null && product.getStock() <= 0) {
            return Result.error("库存不足");
        }
        if ("physical".equals(product.getType()) && product.getRelatedProductId() == null) {
            return Result.error("该实物商品未绑定菜品，暂不可兑换");
        }
        if ("physical".equals(product.getType()) && product.getRelatedProductId() != null) {
            Product relatedProduct = productMapper.selectById(product.getRelatedProductId());
            if (relatedProduct == null || (relatedProduct.getIsActive() != null && relatedProduct.getIsActive() == 0)) {
                return Result.error("该实物商品绑定的菜品不存在或已下架");
            }
        }

        User user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");
        int userPoints = user.getPoints() != null ? user.getPoints() : 0;
        int price = product.getPointsPrice() != null ? product.getPointsPrice() : 0;
        if (userPoints < price) {
            return Result.error("积分不足");
        }

        int limit = product.getLimitPerUser() != null ? product.getLimitPerUser() : 0;
        if (limit > 0) {
            long exchanged = exchangeRecordMapper.selectCount(new LambdaQueryWrapper<PointsExchangeRecord>()
                    .eq(PointsExchangeRecord::getUserId, userId)
                    .eq(PointsExchangeRecord::getProductId, id));
            if (exchanged >= limit) {
                return Result.error("已达兑换上限");
            }
        }

        int rows = pointsProductMapper.deductStockWithVersion(id, product.getVersion());
        if (rows == 0) {
            return Result.error("库存不足，请稍后重试");
        }

        userService.subtractPoints(userId, price, "积分商城兑换: " + product.getName(), 1, userId, "exchange", id);

        String type = product.getType() != null ? product.getType() : "physical";
        String status;
        Long relatedUserCouponId = null;

        if ("coupon".equals(type) && product.getRelatedCouponId() != null) {
            Coupon coupon = couponMapper.selectById(product.getRelatedCouponId());
            if (coupon != null) {
                LocalDateTime start = LocalDateTime.now();
                LocalDateTime end = coupon.getValidType() != null && coupon.getValidType() == 2 && coupon.getEndDate() != null
                        ? coupon.getEndDate().atTime(23, 59, 59)
                        : start.plusDays(coupon.getValidDays() != null ? coupon.getValidDays() : 7);
                UserCoupon uc = new UserCoupon();
                uc.setUserId(userId);
                uc.setCouponId(coupon.getId());
                uc.setStatus("unused");
                uc.setValidStart(start);
                uc.setValidEnd(end);
                userCouponMapper.insert(uc);
                relatedUserCouponId = uc.getId();

                int total = coupon.getTotalCount() != null ? coupon.getTotalCount() : 0;
                if (total > 0) {
                    coupon.setClaimedCount((coupon.getClaimedCount() != null ? coupon.getClaimedCount() : 0) + 1);
                    couponMapper.updateById(coupon);
                }
            }
            status = "completed";
        } else {
            status = "pending";
        }

        PointsExchangeRecord record = new PointsExchangeRecord();
        record.setUserId(userId);
        record.setProductId(id);
        record.setProductNameSnapshot(product.getName());
        record.setPointsPrice(price);
        record.setCashPrice(product.getCashPrice());
        record.setStatus(status);
        record.setProductType(type);
        record.setRelatedUserCouponId(relatedUserCouponId);
        exchangeRecordMapper.insert(record);

        Map<String, Object> result = new HashMap<>();
        result.put("recordId", record.getId());
        result.put("status", status);
        result.put("type", type);
        if (relatedUserCouponId != null) {
            result.put("userCouponId", relatedUserCouponId);
        }
        return Result.success(result);
    }

    @GetMapping("/exchange-records")
    public Result<List<Map<String, Object>>> myExchangeRecords(@RequestAttribute Long userId) {
        LambdaQueryWrapper<PointsExchangeRecord> w = new LambdaQueryWrapper<>();
        w.eq(PointsExchangeRecord::getUserId, userId);
        w.orderByDesc(PointsExchangeRecord::getCreatedAt);
        List<PointsExchangeRecord> records = exchangeRecordMapper.selectList(w);
        List<Map<String, Object>> out = new ArrayList<>();
        for (PointsExchangeRecord r : records) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("productName", r.getProductNameSnapshot());
            m.put("pointsPrice", r.getPointsPrice());
            m.put("cashPrice", r.getCashPrice());
            m.put("status", r.getStatus());
            m.put("trackingNo", r.getTrackingNo());
            m.put("createdAt", r.getCreatedAt());
            PointsProduct p = pointsProductMapper.selectById(r.getProductId());
            if (p != null) {
                m.put("productImage", p.getImage());
                m.put("productType", p.getType());
            }
            out.add(m);
        }
        return Result.success(out);
    }
}
