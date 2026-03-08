package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.entity.*;
import org.example.ordersystem.mapper.*;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@RestController
@RequestMapping("/api/user")
@RequireUser
public class UserPrivilegeController {

    @Autowired
    private MemberPrivilegeMapper memberPrivilegeMapper;
    @Autowired
    private UserPrivilegeClaimMapper userPrivilegeClaimMapper;
    @Autowired
    private UserCouponMapper userCouponMapper;
    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;

    @GetMapping("/my-privileges")
    public Result<List<Map<String, Object>>> myPrivileges(@RequestAttribute Long userId) {
        User user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");

        List<MemberPrivilege> list = memberPrivilegeMapper.selectList(
                new LambdaQueryWrapper<MemberPrivilege>()
                        .eq(MemberPrivilege::getIsActive, 1)
                        .in(MemberPrivilege::getType, "discount", "gift")
                        .orderByAsc(MemberPrivilege::getMinLevel)
                        .orderByAsc(MemberPrivilege::getId)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (MemberPrivilege p : list) {
            Map<String, Object> vo = new LinkedHashMap<>();
            vo.put("id", p.getId());
            vo.put("name", p.getName());
            vo.put("icon", imageDataUriResolver.normalize(
                    menuImagePathResolver.resolvePrivilegeIcon(p.getIcon()),
                    menuImagePathResolver.defaultPrivilegeIcon()
            ));
            vo.put("type", p.getType());
            vo.put("description", p.getDescription());
            vo.put("detailText", p.getDetailText());
            vo.put("relatedCouponId", p.getRelatedCouponId());
            vo.put("relatedDiscount", p.getRelatedDiscount());
            vo.put("minLevel", p.getMinLevel() != null ? p.getMinLevel() : 1);
            vo.put("claimPeriod", p.getClaimPeriod() != null ? p.getClaimPeriod() : "monthly");
            vo.put("claimLimit", p.getClaimLimit() != null ? p.getClaimLimit() : 1);

            int userLevel = user.getLevel() != null ? user.getLevel() : 0;
            boolean unlocked = userLevel >= (p.getMinLevel() != null ? p.getMinLevel() : 1);
            vo.put("unlocked", unlocked);

            int claimedCount = 0;
            if (unlocked) {
                claimedCount = countClaimsInPeriod(userId, p.getId(),
                        p.getClaimPeriod() != null ? p.getClaimPeriod() : "monthly");
            }
            vo.put("claimedCount", claimedCount);

            result.add(vo);
        }
        return Result.success(result);
    }

    @PostMapping("/privileges/{id}/claim")
    @Transactional(rollbackFor = Exception.class)
    public Result<?> claimPrivilege(@RequestAttribute Long userId, @PathVariable Long id) {
        User user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");

        MemberPrivilege privilege = memberPrivilegeMapper.selectById(id);
        if (privilege == null || privilege.getIsActive() == null || privilege.getIsActive() == 0) {
            return Result.error("权益不存在或已下架");
        }

        if (!"discount".equals(privilege.getType()) && !"gift".equals(privilege.getType())) {
            return Result.error("该权益类型不支持领取");
        }

        int minLevel = privilege.getMinLevel() != null ? privilege.getMinLevel() : 1;
        int userLevel = user.getLevel() != null ? user.getLevel() : 0;
        if (userLevel < minLevel) {
            return Result.error("您的会员等级不足，需达到Lv" + minLevel + "才能领取");
        }

        String period = privilege.getClaimPeriod() != null ? privilege.getClaimPeriod() : "monthly";
        int limit = privilege.getClaimLimit() != null ? privilege.getClaimLimit() : 1;
        int claimed = countClaimsInPeriod(userId, id, period);
        if (claimed >= limit) {
            return Result.error("本周期领取次数已达上限");
        }

        Long userCouponId;
        if ("discount".equals(privilege.getType())) {
            userCouponId = createDiscountCoupon(userId, privilege);
        } else {
            userCouponId = createGiftCoupon(userId, privilege);
            if (userCouponId == null) {
                return Result.error("关联的优惠券不存在或已失效");
            }
        }

        UserPrivilegeClaim claim = new UserPrivilegeClaim();
        claim.setUserId(userId);
        claim.setPrivilegeId(id);
        claim.setUserCouponId(userCouponId);
        claim.setClaimedAt(LocalDateTime.now());
        userPrivilegeClaimMapper.insert(claim);

        Map<String, Object> data = new HashMap<>();
        data.put("claimId", claim.getId());
        data.put("userCouponId", userCouponId);
        return Result.success(data);
    }

    @GetMapping("/coupons")
    public Result<List<Map<String, Object>>> myCoupons(
            @RequestAttribute Long userId,
            @RequestParam(required = false, defaultValue = "unused") String status) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<UserCoupon> w = new LambdaQueryWrapper<>();
        w.eq(UserCoupon::getUserId, userId);
        if ("unused".equals(status)) {
            w.eq(UserCoupon::getStatus, "unused");
            w.ge(UserCoupon::getValidEnd, now);
        } else if ("used".equals(status)) {
            w.eq(UserCoupon::getStatus, "used");
        } else if ("expired".equals(status)) {
            w.eq(UserCoupon::getStatus, "unused");
            w.lt(UserCoupon::getValidEnd, now);
        }
        w.orderByDesc(UserCoupon::getCreatedAt);
        List<UserCoupon> list = userCouponMapper.selectList(w);

        List<Map<String, Object>> result = new ArrayList<>();
        Set<Long> couponIds = new HashSet<>();
        for (UserCoupon uc : list) {
            if (uc.getCouponId() != null) couponIds.add(uc.getCouponId());
        }
        Map<Long, Coupon> couponMap = new HashMap<>();
        if (!couponIds.isEmpty()) {
            List<Coupon> coupons = couponMapper.selectBatchIds(couponIds);
            for (Coupon c : coupons) couponMap.put(c.getId(), c);
        }

        for (UserCoupon uc : list) {
            Map<String, Object> vo = new LinkedHashMap<>();
            vo.put("id", uc.getId());
            vo.put("couponId", uc.getCouponId());
            vo.put("status", uc.getStatus());
            vo.put("validStart", uc.getValidStart());
            vo.put("validEnd", uc.getValidEnd());
            vo.put("usedAt", uc.getUsedAt());
            vo.put("createdAt", uc.getCreatedAt());

            Coupon coupon = couponMap.get(uc.getCouponId());
            if (coupon != null) {
                vo.put("couponName", coupon.getName());
                vo.put("couponType", coupon.getType());
                vo.put("couponValue", coupon.getValue());
                vo.put("minSpend", coupon.getMinSpend());
            } else {
                vo.put("couponName", "优惠券");
                vo.put("couponType", 1);
                vo.put("couponValue", BigDecimal.ZERO);
                vo.put("minSpend", BigDecimal.ZERO);
            }

            boolean isExpired = "unused".equals(uc.getStatus())
                    && uc.getValidEnd() != null && uc.getValidEnd().isBefore(now);
            vo.put("displayStatus", "used".equals(uc.getStatus()) ? "used" : (isExpired ? "expired" : "unused"));

            result.add(vo);
        }
        return Result.success(result);
    }

    /**
     * 可用优惠券（下单选券用）
     */
    @GetMapping("/coupons/available")
    public Result<List<Map<String, Object>>> availableCoupons(
            @RequestAttribute Long userId,
            @RequestParam(required = false) BigDecimal orderAmount) {
        LocalDateTime now = LocalDateTime.now();
        List<UserCoupon> list = userCouponMapper.selectList(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getStatus, "unused")
                        .le(UserCoupon::getValidStart, now)
                        .ge(UserCoupon::getValidEnd, now)
                        .orderByDesc(UserCoupon::getCreatedAt)
        );

        Set<Long> couponIds = new HashSet<>();
        for (UserCoupon uc : list) {
            if (uc.getCouponId() != null) couponIds.add(uc.getCouponId());
        }
        Map<Long, Coupon> couponMap = new HashMap<>();
        if (!couponIds.isEmpty()) {
            List<Coupon> coupons = couponMapper.selectBatchIds(couponIds);
            for (Coupon c : coupons) couponMap.put(c.getId(), c);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (UserCoupon uc : list) {
            Coupon coupon = couponMap.get(uc.getCouponId());
            if (coupon == null) continue;

            boolean usable = true;
            if (orderAmount != null && coupon.getMinSpend() != null) {
                usable = orderAmount.compareTo(coupon.getMinSpend()) >= 0;
            }

            BigDecimal discount = calcDiscount(coupon, orderAmount);

            Map<String, Object> vo = new LinkedHashMap<>();
            vo.put("id", uc.getId());
            vo.put("couponId", coupon.getId());
            vo.put("couponName", coupon.getName());
            vo.put("couponType", coupon.getType());
            vo.put("couponValue", coupon.getValue());
            vo.put("minSpend", coupon.getMinSpend());
            vo.put("validEnd", uc.getValidEnd());
            vo.put("usable", usable);
            vo.put("discount", discount);
            result.add(vo);
        }

        result.sort((a, b) -> {
            boolean ua = (boolean) a.get("usable");
            boolean ub = (boolean) b.get("usable");
            if (ua != ub) return ua ? -1 : 1;
            BigDecimal da = (BigDecimal) a.get("discount");
            BigDecimal db = (BigDecimal) b.get("discount");
            return db.compareTo(da);
        });

        return Result.success(result);
    }

    // ==================== 内部方法 ====================

    private int countClaimsInPeriod(Long userId, Long privilegeId, String period) {
        LocalDateTime start = getPeriodStart(period);
        if (start == null) {
            Long count = userPrivilegeClaimMapper.selectCount(
                    new LambdaQueryWrapper<UserPrivilegeClaim>()
                            .eq(UserPrivilegeClaim::getUserId, userId)
                            .eq(UserPrivilegeClaim::getPrivilegeId, privilegeId));
            return count != null ? count.intValue() : 0;
        }
        Long count = userPrivilegeClaimMapper.selectCount(
                new LambdaQueryWrapper<UserPrivilegeClaim>()
                        .eq(UserPrivilegeClaim::getUserId, userId)
                        .eq(UserPrivilegeClaim::getPrivilegeId, privilegeId)
                        .ge(UserPrivilegeClaim::getClaimedAt, start));
        return count != null ? count.intValue() : 0;
    }

    private LocalDateTime getPeriodStart(String period) {
        LocalDate today = LocalDate.now();
        switch (period) {
            case "daily":
                return today.atStartOfDay();
            case "weekly":
                return today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
            case "monthly":
                return today.withDayOfMonth(1).atStartOfDay();
            case "once":
                return null;
            default:
                return today.withDayOfMonth(1).atStartOfDay();
        }
    }

    private Long createDiscountCoupon(Long userId, MemberPrivilege privilege) {
        BigDecimal discountRate = privilege.getRelatedDiscount();
        if (discountRate == null) discountRate = new BigDecimal("9.5");

        Coupon coupon = new Coupon();
        coupon.setName(privilege.getName() + " - 折扣券");
        coupon.setType(2); // 折扣类型
        coupon.setValue(discountRate);
        coupon.setMinSpend(BigDecimal.ZERO);
        coupon.setValidType(1);
        coupon.setValidDays(30);
        coupon.setTotalCount(1);
        coupon.setClaimedCount(1);
        coupon.setUsedCount(0);
        coupon.setLimitPerUser(1);
        coupon.setIsActive(1);
        coupon.setVersion(0);
        couponMapper.insert(coupon);

        LocalDateTime now = LocalDateTime.now();
        UserCoupon uc = new UserCoupon();
        uc.setUserId(userId);
        uc.setCouponId(coupon.getId());
        uc.setStatus("unused");
        uc.setValidStart(now);
        uc.setValidEnd(now.plusDays(30));
        uc.setCreatedAt(now);
        userCouponMapper.insert(uc);

        return uc.getId();
    }

    private Long createGiftCoupon(Long userId, MemberPrivilege privilege) {
        if (privilege.getRelatedCouponId() == null) return null;
        Coupon template = couponMapper.selectById(privilege.getRelatedCouponId());
        if (template == null || template.getIsActive() == null || template.getIsActive() == 0) return null;

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime validEnd;
        if (template.getValidType() != null && template.getValidType() == 2
                && template.getEndDate() != null) {
            validEnd = template.getEndDate().atTime(LocalTime.MAX);
        } else {
            int days = template.getValidDays() != null ? template.getValidDays() : 30;
            validEnd = now.plusDays(days);
        }

        LocalDateTime validStart;
        if (template.getValidType() != null && template.getValidType() == 2
                && template.getStartDate() != null) {
            validStart = template.getStartDate().atStartOfDay();
            if (validStart.isBefore(now)) validStart = now;
        } else {
            validStart = now;
        }

        UserCoupon uc = new UserCoupon();
        uc.setUserId(userId);
        uc.setCouponId(template.getId());
        uc.setStatus("unused");
        uc.setValidStart(validStart);
        uc.setValidEnd(validEnd);
        uc.setCreatedAt(now);
        userCouponMapper.insert(uc);

        return uc.getId();
    }

    private BigDecimal calcDiscount(Coupon coupon, BigDecimal orderAmount) {
        if (orderAmount == null || coupon == null) return BigDecimal.ZERO;
        if (coupon.getMinSpend() != null && orderAmount.compareTo(coupon.getMinSpend()) < 0) {
            return BigDecimal.ZERO;
        }
        int type = coupon.getType() != null ? coupon.getType() : 1;
        BigDecimal value = coupon.getValue() != null ? coupon.getValue() : BigDecimal.ZERO;
        switch (type) {
            case 1: // 满减
                return value.min(orderAmount);
            case 2: // 折扣（value 表示折扣率，如 8.5 表示 85 折）
                BigDecimal rate = BigDecimal.TEN.subtract(value).divide(BigDecimal.TEN, 4, RoundingMode.HALF_UP);
                if (rate.compareTo(BigDecimal.ZERO) < 0) rate = BigDecimal.ZERO;
                return orderAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            case 3: // 免配送费 - 固定额度
                return value;
            default:
                return BigDecimal.ZERO;
        }
    }
}
