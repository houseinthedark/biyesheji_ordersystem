package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.entity.*;
import org.example.ordersystem.mapper.CheckinConfigMapper;
import org.example.ordersystem.mapper.CouponMapper;
import org.example.ordersystem.mapper.UserCheckinMapper;
import org.example.ordersystem.mapper.UserCouponMapper;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/user/checkin")
@RequireUser
public class UserCheckinController {

    @Autowired
    private CheckinConfigMapper checkinConfigMapper;
    @Autowired
    private UserCheckinMapper userCheckinMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private UserCouponMapper userCouponMapper;

    private static final ObjectMapper JSON = new ObjectMapper();

    @GetMapping("/config")
    public Result<Map<String, Object>> config(@RequestAttribute Long userId) {
        List<CheckinConfig> list = checkinConfigMapper.selectList(null);
        CheckinConfig cfg = list.isEmpty() ? defaultConfig() : list.get(0);
        List<Map<String, Object>> rules = parseRules(cfg.getRules());

        boolean todayChecked = userCheckinMapper.selectCount(new LambdaQueryWrapper<UserCheckin>()
                .eq(UserCheckin::getUserId, userId)
                .eq(UserCheckin::getCheckinDate, LocalDate.now())) > 0;

        User user = userService.getById(userId);
        int consecutive = computeConsecutiveDays(userId, user);

        Map<String, Object> result = new HashMap<>();
        result.put("id", cfg.getId());
        result.put("cycleType", cfg.getCycleType());
        result.put("rules", rules);
        result.put("allowMakeup", cfg.getAllowMakeup() != null && cfg.getAllowMakeup() == 1);
        result.put("makeupCost", cfg.getMakeupCost());
        result.put("todayChecked", todayChecked);
        result.put("consecutiveDays", consecutive);
        return Result.success(result);
    }

    @PostMapping
    public Result<Map<String, Object>> doCheckin(@RequestAttribute Long userId) {
        LocalDate today = LocalDate.now();
        long exist = userCheckinMapper.selectCount(new LambdaQueryWrapper<UserCheckin>()
                .eq(UserCheckin::getUserId, userId).eq(UserCheckin::getCheckinDate, today));
        if (exist > 0) return Result.error("今日已签到");

        User user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");

        int consecutive = computeConsecutiveDays(userId, user);
        int newConsecutive = consecutive + 1;

        List<CheckinConfig> list = checkinConfigMapper.selectList(null);
        CheckinConfig cfg = list.isEmpty() ? defaultConfig() : list.get(0);
        List<Map<String, Object>> rules = parseRules(cfg.getRules());
        int cycleLen = rules.size() > 0 ? rules.size() : 7;
        int dayInCycle = ((newConsecutive - 1) % cycleLen) + 1;

        int rewardPoints = 5;
        Long rewardCouponId = null;
        for (Map<String, Object> rule : rules) {
            Object dayObj = rule.get("day");
            int ruleDay = dayObj instanceof Number ? ((Number) dayObj).intValue() : 0;
            if (ruleDay == dayInCycle) {
                Object rpObj = rule.get("rewardPoints");
                if (rpObj instanceof Number) rewardPoints = ((Number) rpObj).intValue();
                Object rcObj = rule.get("rewardCouponId");
                if (rcObj != null && !String.valueOf(rcObj).trim().isEmpty()) {
                    try { rewardCouponId = Long.parseLong(String.valueOf(rcObj).trim()); } catch (Exception ignored) {}
                }
                break;
            }
        }

        UserCheckin uc = new UserCheckin();
        uc.setUserId(userId);
        uc.setCheckinDate(today);
        uc.setRewardPoints(rewardPoints);
        uc.setRewardCouponId(rewardCouponId);
        uc.setIsMakeup(0);
        userCheckinMapper.insert(uc);

        userService.addPoints(userId, rewardPoints, "每日签到(第" + dayInCycle + "天)", 1, userId, "checkin", uc.getId());

        Long userCouponId = null;
        if (rewardCouponId != null) {
            userCouponId = issueCouponToUser(userId, rewardCouponId);
        }

        user.setConsecutiveCheckinDays(newConsecutive);
        userService.updateById(user);

        Map<String, Object> map = new HashMap<>();
        map.put("rewardPoints", rewardPoints);
        map.put("consecutiveDays", newConsecutive);
        map.put("dayInCycle", dayInCycle);
        if (rewardCouponId != null) map.put("rewardCouponId", rewardCouponId);
        if (userCouponId != null) map.put("userCouponId", userCouponId);
        return Result.success(map);
    }

    private int computeConsecutiveDays(Long userId, User user) {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        long yesterdayCount = userCheckinMapper.selectCount(new LambdaQueryWrapper<UserCheckin>()
                .eq(UserCheckin::getUserId, userId)
                .eq(UserCheckin::getCheckinDate, yesterday));
        if (yesterdayCount > 0) {
            return user != null && user.getConsecutiveCheckinDays() != null ? user.getConsecutiveCheckinDays() : 0;
        }
        boolean todayChecked = userCheckinMapper.selectCount(new LambdaQueryWrapper<UserCheckin>()
                .eq(UserCheckin::getUserId, userId)
                .eq(UserCheckin::getCheckinDate, LocalDate.now())) > 0;
        if (todayChecked) {
            return 1;
        }
        return 0;
    }

    private Long issueCouponToUser(Long userId, Long couponId) {
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || (coupon.getIsActive() != null && coupon.getIsActive() == 0)) return null;
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = coupon.getValidType() != null && coupon.getValidType() == 2 && coupon.getEndDate() != null
                ? coupon.getEndDate().atTime(23, 59, 59)
                : start.plusDays(coupon.getValidDays() != null ? coupon.getValidDays() : 7);
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus("unused");
        userCoupon.setValidStart(start);
        userCoupon.setValidEnd(end);
        userCouponMapper.insert(userCoupon);

        int total = coupon.getTotalCount() != null ? coupon.getTotalCount() : 0;
        if (total > 0) {
            coupon.setClaimedCount((coupon.getClaimedCount() != null ? coupon.getClaimedCount() : 0) + 1);
            couponMapper.updateById(coupon);
        }
        return userCoupon.getId();
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseRules(String rulesJson) {
        if (rulesJson == null || rulesJson.trim().isEmpty() || "[]".equals(rulesJson.trim())) {
            return Collections.emptyList();
        }
        try {
            return JSON.readValue(rulesJson, new TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private CheckinConfig defaultConfig() {
        CheckinConfig cfg = new CheckinConfig();
        cfg.setCycleType("weekly");
        cfg.setRules("[{\"day\":1,\"rewardPoints\":5},{\"day\":2,\"rewardPoints\":5},{\"day\":3,\"rewardPoints\":5},{\"day\":4,\"rewardPoints\":5},{\"day\":5,\"rewardPoints\":5},{\"day\":6,\"rewardPoints\":5},{\"day\":7,\"rewardPoints\":50}]");
        cfg.setAllowMakeup(1);
        cfg.setMakeupCost(20);
        return cfg;
    }
}
