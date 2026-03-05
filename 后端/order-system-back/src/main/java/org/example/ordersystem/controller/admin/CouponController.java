package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Coupon;
import org.example.ordersystem.mapper.CouponMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/marketing/coupons")
@RequireAdmin
public class CouponController {
    @Autowired
    private CouponMapper couponMapper;

    @GetMapping
    public Result<PageResult<Coupon>> getCoupons(PageQuery pageQuery, @RequestParam(required = false) Integer type) {
        Page<Coupon> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<Coupon> w = new LambdaQueryWrapper<>();
        if (type != null) w.eq(Coupon::getType, type);
        w.orderByDesc(Coupon::getCreatedAt);
        Page<Coupon> result = couponMapper.selectPage(page, w);
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize()));
    }

    @PostMapping
    public Result<Void> createCoupon(@RequestBody Map<String, Object> body) {
        Coupon coupon = new Coupon();
        applyBody(coupon, body);
        if (coupon.getIsActive() == null) coupon.setIsActive(1);
        couponMapper.insert(coupon);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateCoupon(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) return Result.error("优惠券不存在");
        applyBody(coupon, body);
        coupon.setId(id);
        couponMapper.updateById(coupon);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteCoupon(@PathVariable Long id) {
        couponMapper.deleteById(id);
        return Result.success();
    }

    private void applyBody(Coupon coupon, Map<String, Object> body) {
        if (body == null) return;
        if (body.containsKey("name")) coupon.setName(RequestValueUtil.toStringValue(body.get("name")));
        if (body.containsKey("type")) coupon.setType(parseType(body.get("type")));
        if (body.containsKey("value")) coupon.setValue(RequestValueUtil.toBigDecimal(body.get("value")));
        if (body.containsKey("minSpend")) coupon.setMinSpend(RequestValueUtil.toBigDecimal(body.get("minSpend")));
        if (body.containsKey("validType")) coupon.setValidType(parseValidType(body.get("validType")));
        if (body.containsKey("validDays")) coupon.setValidDays(RequestValueUtil.toInteger(body.get("validDays")));
        if (body.containsKey("startDate")) coupon.setStartDate(toLocalDate(body.get("startDate")));
        if (body.containsKey("endDate")) coupon.setEndDate(toLocalDate(body.get("endDate")));
        if (body.containsKey("totalCount")) coupon.setTotalCount(RequestValueUtil.toInteger(body.get("totalCount")));
        if (body.containsKey("claimedCount")) coupon.setClaimedCount(RequestValueUtil.toInteger(body.get("claimedCount")));
        if (body.containsKey("usedCount")) coupon.setUsedCount(RequestValueUtil.toInteger(body.get("usedCount")));
        if (body.containsKey("limitPerUser")) coupon.setLimitPerUser(RequestValueUtil.toInteger(body.get("limitPerUser")));
        if (body.containsKey("channels")) coupon.setChannels(RequestValueUtil.toJsonString(body.get("channels")));
        if (body.containsKey("isActive")) coupon.setIsActive(RequestValueUtil.toInteger(body.get("isActive")));
    }

    private Integer parseType(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).intValue();
        String s = String.valueOf(v).trim();
        if ("cash".equalsIgnoreCase(s)) return 1;
        if ("discount".equalsIgnoreCase(s)) return 2;
        if ("free_delivery".equalsIgnoreCase(s)) return 3;
        return RequestValueUtil.toInteger(v);
    }

    private Integer parseValidType(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).intValue();
        String s = String.valueOf(v).trim();
        if ("days".equalsIgnoreCase(s)) return 1;
        if ("range".equalsIgnoreCase(s)) return 2;
        return RequestValueUtil.toInteger(v);
    }

    private LocalDate toLocalDate(Object value) {
        if (value == null) return null;
        if (value instanceof LocalDate) return (LocalDate) value;
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) return null;
        return LocalDate.parse(s.length() >= 10 ? s.substring(0, 10) : s);
    }
}
