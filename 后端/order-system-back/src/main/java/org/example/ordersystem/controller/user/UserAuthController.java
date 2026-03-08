package org.example.ordersystem.controller.user;

import cn.hutool.core.util.StrUtil;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.common.constant.RoleConstant;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.ImageStorageService;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.common.util.JwtUtil;
import org.example.ordersystem.entity.MemberLevelConfig;
import org.example.ordersystem.entity.User;
import org.example.ordersystem.mapper.MemberLevelConfigMapper;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 用户端认证Controller
 */
@RestController
@RequestMapping("/api/user/auth")
public class UserAuthController {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;
    @Autowired
    private ImageStorageService imageStorageService;
    @Autowired
    private MemberLevelConfigMapper memberLevelConfigMapper;

    /**
     * 模拟发送登录验证码（仅校验手机号格式）
     */
    @PostMapping("/send-code")
    public Result<Map<String, Object>> sendCode(@RequestBody Map<String, Object> params) {
        String phone = RequestValueUtil.toStringValue(params.get("phone"));
        if (StrUtil.isBlank(phone)) {
            return Result.error("手机号不能为空");
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            return Result.error("手机号格式不正确");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("phone", phone);
        result.put("mockCode", "666666");
        result.put("message", "验证码已模拟发送");
        return Result.success(result);
    }

    /**
     * 用户登录（手机号+验证码）
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, Object> params) {
        String phone = RequestValueUtil.toStringValue(params.get("phone"));
        String code = RequestValueUtil.toStringValue(params.get("code"));

        if (StrUtil.isBlank(phone)) {
            return Result.error("手机号不能为空");
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            return Result.error("手机号格式不正确");
        }
        if (StrUtil.isBlank(code)) {
            return Result.error("验证码不能为空");
        }

        // TODO: 验证验证码（这里简化处理，实际应该调用短信服务验证）
        // 如果验证码正确，继续处理

        // 查询用户是否存在
        User user = userService.lambdaQuery()
                .eq(User::getPhone, phone)
                .one();

        // 如果用户不存在，自动注册
        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(phone.length() - 6));
            user.setAvatar(menuImagePathResolver.defaultUserAvatar());
            user.setLevel(1); // 默认青铜
            user.setCurrentExp(0);
            user.setNextLevelExp(100);
            user.setPoints(0);
            user.setBalance(new java.math.BigDecimal("0.00"));
            user.setTotalRecharge(new java.math.BigDecimal("0.00"));
            user.setTotalSpent(new java.math.BigDecimal("0.00"));
            user.setConsecutiveCheckinDays(0);
            user.setWheelFreeSpins(0);
            user.setNoPasswordPay(0);
            user.setIsBanned(0);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            userService.save(user);
        } else {
            // 更新最后登录时间
            user.setLastLoginAt(LocalDateTime.now());
            userService.updateById(user);
        }

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), RoleConstant.ROLE_USER);

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("phone", user.getPhone());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("name", user.getNickname());
        userInfo.put("avatar", imageDataUriResolver.normalize(
                menuImagePathResolver.resolveUserAvatar(user.getAvatar()),
                menuImagePathResolver.defaultUserAvatar()
        ));
        userInfo.put("gender", user.getGender() != null ? user.getGender() : 0);
        userInfo.put("birthday", user.getBirthday());
        userInfo.put("level", user.getLevel());
        userInfo.put("points", user.getPoints());
        userInfo.put("balance", user.getBalance());
        result.put("userInfo", userInfo);

        return Result.success(result);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/profile")
    @RequireUser
    public Result<Map<String, Object>> getProfile(@RequestAttribute Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("phone", user.getPhone());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("name", user.getNickname());
        userInfo.put("avatar", imageDataUriResolver.normalize(
                menuImagePathResolver.resolveUserAvatar(user.getAvatar()),
                menuImagePathResolver.defaultUserAvatar()
        ));
        userInfo.put("gender", user.getGender() != null ? user.getGender() : 0);
        userInfo.put("birthday", user.getBirthday());
        int exp = user.getCurrentExp() != null ? user.getCurrentExp() : 0;
        int level = exp >= 1000 ? 3 : exp >= 500 ? 2 : exp >= 1 ? 1 : 0;
        userInfo.put("level", level);
        userInfo.put("currentExp", exp);
        userInfo.put("nextLevelExp", 1000);
        MemberLevelConfig currentConfig = memberLevelConfigMapper.selectByLevel(level > 0 ? level : 1);
        String levelName = currentConfig != null ? currentConfig.getName() : null;
        userInfo.put("levelName", levelName != null ? levelName : (level >= 3 ? "黑金" : level >= 2 ? "黄金" : "青铜"));
        userInfo.put("points", user.getPoints());
        userInfo.put("balance", user.getBalance());
        userInfo.put("totalRecharge", user.getTotalRecharge());
        userInfo.put("totalSpent", user.getTotalSpent());
        userInfo.put("noPasswordPayEnabled", user.getNoPasswordPay() != null && user.getNoPasswordPay() == 1);

        return Result.success(userInfo);
    }

    /**
     * 更新个人资料（昵称、头像、性别、生日、免密支付）
     */
    @PutMapping("/profile")
    @RequireUser
    public Result<?> updateProfile(@RequestAttribute Long userId, @RequestBody Map<String, Object> params) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (params.containsKey("nickname")) {
            user.setNickname(params.get("nickname") != null ? params.get("nickname").toString().trim() : null);
        }
        if (params.containsKey("avatar")) {
            String rawAvatar = params.get("avatar") != null ? params.get("avatar").toString() : null;
            user.setAvatar(imageStorageService.saveBase64ImageIfNeeded(rawAvatar, "user-avatar"));
        }
        if (params.containsKey("gender")) {
            Integer gender = RequestValueUtil.toInteger(params.get("gender"));
            user.setGender(gender == null ? 0 : gender);
        }
        if (params.containsKey("birthday")) {
            Object b = params.get("birthday");
            if (b == null || b.toString().isEmpty()) {
                user.setBirthday(null);
            } else {
                String s = b.toString();
                try {
                    if (s.length() <= 7) {
                        // MM-DD 或 M-D 补全为当年
                        String[] parts = s.split("-");
                        int month = Integer.parseInt(parts[0].trim());
                        int day = Integer.parseInt(parts[1].trim());
                        user.setBirthday(LocalDate.of(Year.now().getValue(), month, day));
                    } else {
                        String dateStr = s.length() >= 10 ? s.substring(0, 10) : s;
                        user.setBirthday(LocalDate.parse(dateStr));
                    }
                } catch (Exception e) {
                    user.setBirthday(null);
                }
            }
        }
        if (params.containsKey("noPasswordPayEnabled")) {
            Integer enabled = RequestValueUtil.toInteger(params.get("noPasswordPayEnabled"));
            user.setNoPasswordPay(enabled != null && enabled == 1 ? 1 : 0);
        }
        userService.updateById(user);
        return Result.success();
    }
}
