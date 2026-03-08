package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.ImageStorageService;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.MemberLevelConfig;
import org.example.ordersystem.entity.MemberPrivilege;
import org.example.ordersystem.entity.MemberTask;
import org.example.ordersystem.entity.RechargePackage;
import org.example.ordersystem.entity.User;
import org.example.ordersystem.mapper.MemberLevelConfigMapper;
import org.example.ordersystem.mapper.MemberPrivilegeMapper;
import org.example.ordersystem.mapper.MemberTaskMapper;
import org.example.ordersystem.mapper.RechargePackageMapper;
import org.example.ordersystem.mapper.UserMapper;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会员管理Controller
 */
@RestController
@RequestMapping("/api/admin/members")
@RequireAdmin
public class MemberController {

    @Autowired
    private UserService userService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MemberLevelConfigMapper memberLevelConfigMapper;
    @Autowired
    private MemberPrivilegeMapper memberPrivilegeMapper;
    @Autowired
    private RechargePackageMapper rechargePackageMapper;
    @Autowired
    private MemberTaskMapper memberTaskMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;
    @Autowired
    private ImageStorageService imageStorageService;

    // ========== 以下路径必须写在 /{id} 之前，否则 "levels"/"privileges" 等会被当作 id 解析 ==========

    /**
     * 等级配置列表（GET /api/admin/members/levels）
     */
    @GetMapping("/levels")
    public Result<List<MemberLevelConfig>> getLevelConfigs() {
        List<MemberLevelConfig> list = memberLevelConfigMapper.selectList(
                new LambdaQueryWrapper<MemberLevelConfig>().orderByAsc(MemberLevelConfig::getLevel));
        for (MemberLevelConfig c : list) {
            c.setCardBgImage(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolveMemberCardBg(c.getCardBgImage()),
                    menuImagePathResolver.defaultMemberCardBg()
            ));
        }
        return Result.success(list);
    }

    /**
     * 会员等级在系统设计阶段已固定，后台不再允许修改
     * 若确需调整，请通过运维/DB脚本直接修改数据库配置
     */
    @PutMapping("/levels/{id}")
    public Result<Void> updateLevelConfig(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return Result.error("会员等级配置已在系统设计阶段固定，后台不可修改");
    }

    /**
     * 权益库 CRUD
     */
    @GetMapping("/privileges")
    public Result<List<MemberPrivilege>> getPrivileges() {
        List<MemberPrivilege> list = memberPrivilegeMapper.selectList(
                new LambdaQueryWrapper<MemberPrivilege>().orderByAsc(MemberPrivilege::getId));
        for (MemberPrivilege p : list) {
            p.setIcon(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolvePrivilegeIcon(p.getIcon()),
                    menuImagePathResolver.defaultPrivilegeIcon()
            ));
        }
        return Result.success(list);
    }

    @PostMapping("/privileges")
    public Result<MemberPrivilege> createPrivilege(@RequestBody Map<String, Object> body) {
        MemberPrivilege one = new MemberPrivilege();
        applyPrivilegeBody(one, body);
        if (one.getIsActive() == null) one.setIsActive(true);
        memberPrivilegeMapper.insert(one);
        return Result.success(one);
    }

    @PutMapping("/privileges/{id}")
    public Result<Void> updatePrivilege(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Long pk = Long.parseLong(id);
        MemberPrivilege one = memberPrivilegeMapper.selectById(pk);
        if (one == null) return Result.error("权益不存在");
        applyPrivilegeBody(one, body);
        one.setId(pk);
        memberPrivilegeMapper.updateById(one);
        return Result.success();
    }

    @DeleteMapping("/privileges/{id}")
    public Result<Void> deletePrivilege(@PathVariable String id) {
        Long pk = Long.parseLong(id);
        if (memberPrivilegeMapper.selectById(pk) == null) return Result.error("权益不存在");
        memberPrivilegeMapper.deleteById(pk);
        return Result.success();
    }

    /**
     * 储值规则 CRUD
     */
    @GetMapping("/recharge-packages")
    public Result<List<RechargePackage>> getRechargePackages() {
        List<RechargePackage> list = rechargePackageMapper.selectList(
                new LambdaQueryWrapper<RechargePackage>().orderByAsc(RechargePackage::getSort).orderByAsc(RechargePackage::getId));
        return Result.success(list);
    }

    @PostMapping("/recharge-packages")
    public Result<RechargePackage> createRechargePackage(@RequestBody Map<String, Object> body) {
        RechargePackage one = new RechargePackage();
        applyRechargePackageBody(one, body);
        if (one.getIsActive() == null) one.setIsActive(true);
        rechargePackageMapper.insert(one);
        return Result.success(one);
    }

    @PutMapping("/recharge-packages/{id}")
    public Result<Void> updateRechargePackage(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Long pk = Long.parseLong(id);
        RechargePackage one = rechargePackageMapper.selectById(pk);
        if (one == null) return Result.error("储值规则不存在");
        applyRechargePackageBody(one, body);
        one.setId(pk);
        rechargePackageMapper.updateById(one);
        return Result.success();
    }

    @DeleteMapping("/recharge-packages/{id}")
    public Result<Void> deleteRechargePackage(@PathVariable String id) {
        Long pk = Long.parseLong(id);
        if (rechargePackageMapper.selectById(pk) == null) return Result.error("储值规则不存在");
        rechargePackageMapper.deleteById(pk);
        return Result.success();
    }

    /**
     * 任务管理 CRUD
     */
    @GetMapping("/tasks")
    public Result<List<MemberTask>> getTasks() {
        List<MemberTask> list = memberTaskMapper.selectList(
                new LambdaQueryWrapper<MemberTask>().orderByAsc(MemberTask::getId));
        return Result.success(list);
    }

    @PostMapping("/tasks")
    public Result<MemberTask> createTask(@RequestBody Map<String, Object> body) {
        MemberTask one = new MemberTask();
        applyTaskBody(one, body);
        if (one.getIsActive() == null) one.setIsActive(true);
        memberTaskMapper.insert(one);
        return Result.success(one);
    }

    @PutMapping("/tasks/{id}")
    public Result<Void> updateTask(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Long pk = Long.parseLong(id);
        MemberTask one = memberTaskMapper.selectById(pk);
        if (one == null) return Result.error("任务不存在");
        applyTaskBody(one, body);
        one.setId(pk);
        memberTaskMapper.updateById(one);
        return Result.success();
    }

    @DeleteMapping("/tasks/{id}")
    public Result<Void> deleteTask(@PathVariable String id) {
        Long pk = Long.parseLong(id);
        if (memberTaskMapper.selectById(pk) == null) return Result.error("任务不存在");
        memberTaskMapper.deleteById(pk);
        return Result.success();
    }

    /**
     * 获取会员列表
     */
    @GetMapping
    public Result<PageResult<User>> getMembers(PageQuery pageQuery,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Integer level,
                                               @RequestParam(required = false) Integer isBanned) {
        Page<User> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword));
        }
        if (level != null) {
            wrapper.eq(User::getLevel, level);
        }
        if (isBanned != null) {
            wrapper.eq(User::getIsBanned, isBanned);
        }

        wrapper.orderByDesc(User::getCreatedAt);
        Page<User> result = userService.page(page, wrapper);

        Map<Integer, MemberLevelConfig> levelConfigMap = loadLevelConfigMap();
        PageResult<User> pageResult = new PageResult<>();
        for (User u : result.getRecords()) {
            u.setAvatar(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolveUserAvatar(u.getAvatar()),
                    menuImagePathResolver.defaultUserAvatar()
            ));
            enrichLevelInfo(u, levelConfigMap);
        }
        pageResult.setList(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setPage(pageQuery.getPage());
        pageResult.setPageSize(pageQuery.getPageSize());

        return Result.success(pageResult);
    }

    /**
     * 获取会员详情
     */
    @GetMapping("/{id}")
    public Result<User> getMember(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("会员不存在");
        }
        user.setAvatar(imageDataUriResolver.normalize(
                menuImagePathResolver.resolveUserAvatar(user.getAvatar()),
                menuImagePathResolver.defaultUserAvatar()
        ));
        enrichLevelInfo(user, loadLevelConfigMap());
        return Result.success(user);
    }

    private Map<Integer, MemberLevelConfig> loadLevelConfigMap() {
        List<MemberLevelConfig> configs = memberLevelConfigMapper.selectList(
                new LambdaQueryWrapper<MemberLevelConfig>().orderByAsc(MemberLevelConfig::getLevel));
        Map<Integer, MemberLevelConfig> map = new HashMap<>();
        for (MemberLevelConfig c : configs) {
            map.put(c.getLevel(), c);
        }
        return map;
    }

    private void enrichLevelInfo(User user, Map<Integer, MemberLevelConfig> configMap) {
        int exp = user.getCurrentExp() != null ? user.getCurrentExp() : 0;
        int level = exp >= 1000 ? 3 : exp >= 500 ? 2 : exp >= 1 ? 1 : 0;
        user.setLevel(level);
        user.setNextLevelExp(1000);
        MemberLevelConfig current = configMap.get(level);
        if (current != null) {
            user.setLevelName(current.getName());
        } else {
            user.setLevelName(level >= 3 ? "黑金" : level >= 2 ? "黄金" : "青铜");
        }
    }

    /**
     * 调整积分
     */
    @PostMapping("/{id}/points/adjust")
    public Result<?> adjustPoints(@PathVariable Long id,
                                   @RequestBody Map<String, Object> params,
                                   @RequestAttribute Long userId) {
        Object amountObj = params.get("amount");
        String reason = (String) params.get("reason");
        if (amountObj == null || reason == null) {
            return Result.error("参数不能为空");
        }
        int amount = ((Number) amountObj).intValue();

        if (amount > 0) {
            userService.addPoints(id, amount, reason, 2, userId, "admin_adjust", null);
        } else if (amount < 0) {
            userService.subtractPoints(id, -amount, reason, 2, userId, "admin_adjust", null);
        }

        return Result.success();
    }

    /**
     * 调整余额
     */
    @PostMapping("/{id}/balance/adjust")
    public Result<?> adjustBalance(@PathVariable Long id,
                                     @RequestBody Map<String, Object> params,
                                     @RequestAttribute Long userId) {
        Object amountObj = params.get("amount");
        String reason = (String) params.get("reason");
        if (amountObj == null || reason == null) {
            return Result.error("参数不能为空");
        }
        BigDecimal amount = new BigDecimal(amountObj.toString());

        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            userService.addBalance(id, amount, reason, 2, userId, "admin_adjust", null);
        } else if (amount.compareTo(BigDecimal.ZERO) < 0) {
            userService.subtractBalance(id, amount.abs(), reason, 2, userId, "admin_adjust", null);
        }

        return Result.success();
    }

    /**
     * 封禁/解封会员
     */
    @PutMapping("/{id}/ban")
    public Result<?> toggleBan(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer isBanned = RequestValueUtil.toInteger(params != null ? params.get("isBanned") : null);
        if (isBanned == null) {
            return Result.error("参数不能为空");
        }

        User user = userService.getById(id);
        if (user == null) {
            return Result.error("会员不存在");
        }

        user.setIsBanned(isBanned == 1 ? 1 : 0);
        userService.updateById(user);

        return Result.success();
    }

    /**
     * 更新会员资料
     */
    @PutMapping("/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateMember(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("会员不存在");
        }

        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<User>().eq(User::getId, id);

        if (params.containsKey("nickname")) {
            String nickname = params.get("nickname") != null ? params.get("nickname").toString().trim() : null;
            wrapper.set(User::getNickname, nickname);
        }
        if (params.containsKey("avatar")) {
            String rawAvatar = params.get("avatar") != null ? params.get("avatar").toString() : null;
            String saved = imageStorageService.saveBase64ImageIfNeeded(rawAvatar, "user-avatar");
            wrapper.set(User::getAvatar, saved);
        }
        if (params.containsKey("gender")) {
            Integer gender = RequestValueUtil.toInteger(params.get("gender"));
            wrapper.set(User::getGender, gender == null ? 0 : gender);
        }
        if (params.containsKey("birthday")) {
            Object b = params.get("birthday");
            LocalDate birthday = null;
            if (b != null && !b.toString().isEmpty()) {
                String s = b.toString();
                try {
                    if (s.length() <= 7) {
                        String[] parts = s.split("-");
                        int month = Integer.parseInt(parts[0].trim());
                        int day = Integer.parseInt(parts[1].trim());
                        birthday = LocalDate.of(Year.now().getValue(), month, day);
                    } else {
                        String dateStr = s.length() >= 10 ? s.substring(0, 10) : s;
                        birthday = LocalDate.parse(dateStr);
                    }
                } catch (Exception ignored) {}
            }
            wrapper.set(User::getBirthday, birthday);
        }
        if (params.containsKey("phone")) {
            String phone = params.get("phone") != null ? params.get("phone").toString().trim() : null;
            if (phone != null && !phone.isEmpty()) {
                wrapper.set(User::getPhone, phone);
            }
        }
        if (params.containsKey("noPasswordPay")) {
            Integer noPasswordPay = RequestValueUtil.toInteger(params.get("noPasswordPay"));
            wrapper.set(User::getNoPasswordPay, noPasswordPay == null ? 0 : noPasswordPay);
        }
        if (params.containsKey("level")) {
            Integer level = RequestValueUtil.toInteger(params.get("level"));
            if (level != null && level >= 1 && level <= 3) {
                int minExp = level >= 3 ? 1000 : level >= 2 ? 500 : 1;
                int currentExp = minExp;
                wrapper.set(User::getLevel, level);
                wrapper.set(User::getCurrentExp, currentExp);
                wrapper.set(User::getNextLevelExp, 1000);
            }
        }

        userMapper.update(null, wrapper);
        return Result.success();
    }

    private void applyPrivilegeBody(MemberPrivilege one, Map<String, Object> body) {
        if (body == null) return;
        if (body.containsKey("name")) one.setName(RequestValueUtil.toStringValue(body.get("name")));
        if (body.containsKey("icon")) {
            one.setIcon(imageStorageService.saveBase64ImageIfNeeded(RequestValueUtil.toStringValue(body.get("icon")), "member-privilege"));
        }
        if (body.containsKey("type")) one.setType(RequestValueUtil.toStringValue(body.get("type")));
        if (body.containsKey("description")) one.setDescription(RequestValueUtil.toStringValue(body.get("description")));
        if (body.containsKey("detailText")) one.setDetailText(RequestValueUtil.toStringValue(body.get("detailText")));
        if (body.containsKey("relatedCouponId")) one.setRelatedCouponId(RequestValueUtil.toLong(body.get("relatedCouponId")));
        if (body.containsKey("relatedDiscount")) one.setRelatedDiscount(RequestValueUtil.toBigDecimal(body.get("relatedDiscount")));
        if (body.containsKey("minLevel")) {
            Integer minLevel = RequestValueUtil.toInteger(body.get("minLevel"));
            one.setMinLevel(minLevel != null && minLevel >= 1 ? minLevel : 1);
        }
        if (body.containsKey("claimPeriod")) {
            String period = RequestValueUtil.toStringValue(body.get("claimPeriod"));
            if (period != null && (period.equals("daily") || period.equals("weekly") || period.equals("monthly") || period.equals("once"))) {
                one.setClaimPeriod(period);
            }
        }
        if (body.containsKey("claimLimit")) {
            Integer limit = RequestValueUtil.toInteger(body.get("claimLimit"));
            one.setClaimLimit(limit != null && limit >= 1 ? limit : 1);
        }
        if (body.containsKey("isActive")) {
            Integer active = RequestValueUtil.toInteger(body.get("isActive"));
            one.setIsActive(active == null ? null : active == 1);
        }
    }

    private void applyRechargePackageBody(RechargePackage one, Map<String, Object> body) {
        if (body == null) return;
        if (body.containsKey("payAmount")) one.setPayAmount(RequestValueUtil.toBigDecimal(body.get("payAmount")));
        if (body.containsKey("actualAmount")) one.setActualAmount(RequestValueUtil.toBigDecimal(body.get("actualAmount")));
        if (body.containsKey("giftAmount")) one.setGiftAmount(RequestValueUtil.toBigDecimal(body.get("giftAmount")));
        if (body.containsKey("tag")) one.setTag(RequestValueUtil.toStringValue(body.get("tag")));
        if (body.containsKey("isActive")) {
            Integer active = RequestValueUtil.toInteger(body.get("isActive"));
            one.setIsActive(active == null ? null : active == 1);
        }
        if (body.containsKey("sort")) one.setSort(RequestValueUtil.toInteger(body.get("sort")));
    }

    private void applyTaskBody(MemberTask one, Map<String, Object> body) {
        if (body == null) return;
        if (body.containsKey("name")) one.setName(RequestValueUtil.toStringValue(body.get("name")));
        if (body.containsKey("type")) one.setType(RequestValueUtil.toStringValue(body.get("type")));
        if (body.containsKey("rewardPoints")) one.setRewardPoints(RequestValueUtil.toInteger(body.get("rewardPoints")));
        if (body.containsKey("jumpUrl")) one.setJumpUrl(RequestValueUtil.toStringValue(body.get("jumpUrl")));
        if (body.containsKey("description")) one.setDescription(RequestValueUtil.toStringValue(body.get("description")));
        if (body.containsKey("isActive")) {
            Integer active = RequestValueUtil.toInteger(body.get("isActive"));
            one.setIsActive(active == null ? null : active == 1);
        }
        if (body.containsKey("dailyLimit")) one.setDailyLimit(RequestValueUtil.toInteger(body.get("dailyLimit")));
    }
}
