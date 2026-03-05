package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.entity.Coupon;
import org.example.ordersystem.entity.UserCoupon;
import org.example.ordersystem.mapper.CouponMapper;
import org.example.ordersystem.mapper.UserCouponMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/user/coupons")
@RequireUser
public class UserCouponController {

    @Autowired
    private UserCouponMapper userCouponMapper;
    @Autowired
    private CouponMapper couponMapper;

    @GetMapping("/my")
    public Result<List<Map<String, Object>>> myCoupons(@RequestAttribute Long userId,
                                                       @RequestParam(required = false) String status) {
        LambdaQueryWrapper<UserCoupon> w = new LambdaQueryWrapper<>();
        w.eq(UserCoupon::getUserId, userId);
        if (status != null && !status.isEmpty()) w.eq(UserCoupon::getStatus, status);
        w.orderByDesc(UserCoupon::getCreatedAt);
        List<UserCoupon> list = userCouponMapper.selectList(w);
        List<Map<String, Object>> out = new ArrayList<>();
        for (UserCoupon uc : list) {
            Coupon c = couponMapper.selectById(uc.getCouponId());
            Map<String, Object> m = new HashMap<>();
            m.put("id", uc.getId());
            m.put("couponId", uc.getCouponId());
            m.put("status", uc.getStatus());
            m.put("validStart", uc.getValidStart());
            m.put("validEnd", uc.getValidEnd());
            if (c != null) {
                m.put("name", c.getName());
                m.put("type", c.getType());
                m.put("value", c.getValue());
                m.put("minSpend", c.getMinSpend());
            }
            out.add(m);
        }
        return Result.success(out);
    }

    @GetMapping("/available")
    public Result<List<Coupon>> available(@RequestAttribute Long userId) {
        LambdaQueryWrapper<Coupon> w = new LambdaQueryWrapper<>();
        w.eq(Coupon::getIsActive, 1);
        w.le(Coupon::getStartDate, LocalDate.now());
        w.ge(Coupon::getEndDate, LocalDate.now());
        w.apply("claimed_count < total_count");
        w.orderByDesc(Coupon::getCreatedAt);
        return Result.success(couponMapper.selectList(w));
    }

    @PostMapping("/{couponId}/claim")
    public Result<UserCoupon> claim(@RequestAttribute Long userId, @PathVariable Long couponId) {
        Coupon c = couponMapper.selectById(couponId);
        if (c == null || (c.getIsActive() != null && c.getIsActive() == 0)) return Result.error("优惠券不存在或已下架");
        if (c.getClaimedCount() >= c.getTotalCount()) return Result.error("已领完");
        long count = userCouponMapper.selectCount(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId).eq(UserCoupon::getCouponId, couponId));
        if (count >= (c.getLimitPerUser() != null ? c.getLimitPerUser() : 1)) return Result.error("已达领取上限");
        java.time.LocalDateTime start = LocalDateTime.now();
        java.time.LocalDateTime end = c.getValidType() != null && c.getValidType() == 2 && c.getEndDate() != null
                ? c.getEndDate().atTime(23, 59, 59)
                : start.plusDays(c.getValidDays() != null ? c.getValidDays() : 7);
        UserCoupon uc = new UserCoupon();
        uc.setUserId(userId);
        uc.setCouponId(couponId);
        uc.setStatus("unused");
        uc.setValidStart(start);
        uc.setValidEnd(end);
        userCouponMapper.insert(uc);
        c.setClaimedCount((c.getClaimedCount() != null ? c.getClaimedCount() : 0) + 1);
        couponMapper.updateById(c);
        return Result.success(uc);
    }
}
