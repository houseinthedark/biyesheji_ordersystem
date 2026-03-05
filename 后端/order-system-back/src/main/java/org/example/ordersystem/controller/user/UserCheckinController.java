package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.entity.CheckinConfig;
import org.example.ordersystem.entity.User;
import org.example.ordersystem.entity.UserCheckin;
import org.example.ordersystem.mapper.CheckinConfigMapper;
import org.example.ordersystem.mapper.UserCheckinMapper;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    @GetMapping("/config")
    public Result<CheckinConfig> config() {
        List<CheckinConfig> list = checkinConfigMapper.selectList(null);
        if (list.isEmpty()) return Result.success(new CheckinConfig());
        return Result.success(list.get(0));
    }

    @PostMapping
    public Result<Map<String, Object>> doCheckin(@RequestAttribute Long userId) {
        LocalDate today = LocalDate.now();
        long exist = userCheckinMapper.selectCount(new LambdaQueryWrapper<UserCheckin>()
                .eq(UserCheckin::getUserId, userId).eq(UserCheckin::getCheckinDate, today));
        if (exist > 0) return Result.error("今日已签到");
        List<CheckinConfig> list = checkinConfigMapper.selectList(null);
        int rewardPoints = 10;
        if (!list.isEmpty() && list.get(0).getRules() != null) {
            try {
                String r = list.get(0).getRules().replaceAll("[^0-9]", "");
                if (!r.isEmpty()) rewardPoints = Integer.parseInt(r.substring(0, Math.min(3, r.length())));
            } catch (Exception e) { }
        }
        UserCheckin uc = new UserCheckin();
        uc.setUserId(userId);
        uc.setCheckinDate(today);
        uc.setRewardPoints(rewardPoints);
        uc.setIsMakeup(0);
        userCheckinMapper.insert(uc);
        userService.addPoints(userId, rewardPoints, "每日签到", 1, userId, "checkin", uc.getId());
        User user = userService.getById(userId);
        int consecutive = 1;
        if (user != null) {
            consecutive = (user.getConsecutiveCheckinDays() != null ? user.getConsecutiveCheckinDays() : 0) + 1;
            user.setConsecutiveCheckinDays(consecutive);
            userService.updateById(user);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("rewardPoints", rewardPoints);
        map.put("consecutiveDays", consecutive);
        return Result.success(map);
    }
}
