package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Campaign;
import org.example.ordersystem.entity.Coupon;
import org.example.ordersystem.entity.MemberPrivilege;
import org.example.ordersystem.entity.PointsProduct;
import org.example.ordersystem.mapper.CampaignMapper;
import org.example.ordersystem.mapper.CheckinConfigMapper;
import org.example.ordersystem.mapper.CouponMapper;
import org.example.ordersystem.mapper.MemberPrivilegeMapper;
import org.example.ordersystem.mapper.PointsProductMapper;
import org.example.ordersystem.entity.CheckinConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/marketing/coupons")
@RequireAdmin
public class CouponController {
    private static final ObjectMapper JSON = new ObjectMapper();

    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private CampaignMapper campaignMapper;
    @Autowired
    private PointsProductMapper pointsProductMapper;
    @Autowired
    private CheckinConfigMapper checkinConfigMapper;
    @Autowired
    private MemberPrivilegeMapper memberPrivilegeMapper;

    @GetMapping
    public Result<PageResult<Coupon>> getCoupons(PageQuery pageQuery, @RequestParam(required = false) String type) {
        Page<Coupon> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<Coupon> w = new LambdaQueryWrapper<>();
        Integer parsedType = parseType(type);
        if (parsedType != null) w.eq(Coupon::getType, parsedType);
        w.orderByDesc(Coupon::getCreatedAt);
        Page<Coupon> result = couponMapper.selectPage(page, w);
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize()));
    }

    @PostMapping
    public Result<Coupon> createCoupon(@RequestBody Map<String, Object> body) {
        Coupon coupon = new Coupon();
        applyBody(coupon, body);
        if (coupon.getIsActive() == null) coupon.setIsActive(1);
        // 数据库 channels 字段 NOT NULL，未传时默认空数组 JSON
        if (coupon.getChannels() == null || coupon.getChannels().isEmpty()) coupon.setChannels("[]");
        // 空了既补：优先复用已删除的 id
        long nextId = nextAvailableCouponId();
        coupon.setId(nextId);
        couponMapper.insert(coupon);
        return Result.success(coupon);
    }

    @PutMapping("/{id}")
    public Result<Void> updateCoupon(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) return Result.error("优惠券不存在");
        applyBody(coupon, body);
        coupon.setId(id);
        if (coupon.getChannels() == null || coupon.getChannels().isEmpty()) coupon.setChannels("[]");
        couponMapper.updateById(coupon);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteCoupon(@PathVariable Long id) {
        String refMsg = checkCouponReferenced(id);
        if (refMsg != null) return Result.error(refMsg);
        couponMapper.deleteById(id);
        return Result.success();
    }

    /** 计算最小可用 id（空了既补） */
    private long nextAvailableCouponId() {
        List<Long> ids = couponMapper.selectAllIdsOrderById();
        long candidate = 1;
        for (Long id : ids) {
            if (id > candidate) break;
            candidate = id + 1;
        }
        return candidate;
    }

    /** 检查优惠券是否被进行中的活动或启用的积分商城/签到/会员权益引用；被引用则返回提示文案，否则 null */
    private String checkCouponReferenced(Long couponId) {
        LocalDateTime now = LocalDateTime.now();
        // 活动：进行中且 reward 含该 couponId
        LambdaQueryWrapper<Campaign> cw = new LambdaQueryWrapper<>();
        cw.eq(Campaign::getIsActive, 1);
        cw.le(Campaign::getStartTime, now);
        cw.ge(Campaign::getEndTime, now);
        List<Campaign> campaigns = campaignMapper.selectList(cw);
        for (Campaign c : campaigns) {
            if (c.getReward() == null || c.getReward().isEmpty()) continue;
            try {
                JsonNode node = JSON.readTree(c.getReward());
                if (node.has("type") && "coupon".equals(node.get("type").asText())
                    && node.has("couponId") && node.get("couponId").asLong() == couponId) {
                    return "该优惠券正在被使用中：活动「" + c.getTitle() + "」，无法删除。";
                }
            } catch (Exception ignored) { }
        }
        // 积分商城：启用且 related_coupon_id = couponId
        LambdaQueryWrapper<PointsProduct> pw = new LambdaQueryWrapper<>();
        pw.eq(PointsProduct::getIsActive, 1);
        pw.eq(PointsProduct::getRelatedCouponId, couponId);
        List<PointsProduct> products = pointsProductMapper.selectList(pw);
        if (!products.isEmpty()) {
            return "该优惠券正在被使用中：积分商城商品「" + products.get(0).getName() + "」，无法删除。";
        }
        // 签到：checkin_config.rules 中任意 rewardCouponId = couponId
        List<CheckinConfig> configs = checkinConfigMapper.selectList(null);
        for (CheckinConfig cfg : configs) {
            if (cfg.getRules() == null || cfg.getRules().isEmpty()) continue;
            try {
                JsonNode arr = JSON.readTree(cfg.getRules());
                if (!arr.isArray()) continue;
                for (JsonNode rule : arr) {
                    if (rule.has("rewardCouponId") && rule.get("rewardCouponId").asLong() == couponId) {
                        return "该优惠券正在被使用中：签到奖励，无法删除。";
                    }
                }
            } catch (Exception ignored) { }
        }
        // 会员权益：启用且 related_coupon_id = couponId
        LambdaQueryWrapper<MemberPrivilege> mw = new LambdaQueryWrapper<>();
        mw.eq(MemberPrivilege::getIsActive, 1);
        mw.eq(MemberPrivilege::getRelatedCouponId, couponId);
        List<MemberPrivilege> privileges = memberPrivilegeMapper.selectList(mw);
        if (!privileges.isEmpty()) {
            return "该优惠券正在被使用中：会员权益「" + privileges.get(0).getName() + "」，无法删除。";
        }
        return null;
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
