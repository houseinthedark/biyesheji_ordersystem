package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.BalanceLog;
import org.example.ordersystem.entity.RechargePackage;
import org.example.ordersystem.entity.User;
import org.example.ordersystem.mapper.BalanceLogMapper;
import org.example.ordersystem.mapper.RechargePackageMapper;
import org.example.ordersystem.mapper.UserMapper;
import org.example.ordersystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user/wallet")
@RequireUser
public class UserWalletController {

    @Autowired
    private UserService userService;
    @Autowired
    private BalanceLogMapper balanceLogMapper;
    @Autowired
    private RechargePackageMapper rechargePackageMapper;
    @Autowired
    private UserMapper userMapper;

    @GetMapping("/balance")
    public Result<Map<String, Object>> getBalance(@RequestAttribute Long userId) {
        User user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");
        Map<String, Object> map = new HashMap<>();
        map.put("balance", user.getBalance());
        map.put("totalRecharge", user.getTotalRecharge());
        return Result.success(map);
    }

    @GetMapping("/logs")
    public Result<PageResult<BalanceLog>> getLogs(PageQuery pageQuery, @RequestAttribute Long userId) {
        Page<BalanceLog> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<BalanceLog> w = new LambdaQueryWrapper<>();
        w.eq(BalanceLog::getUserId, userId);
        w.orderByDesc(BalanceLog::getCreatedAt);
        Page<BalanceLog> result = balanceLogMapper.selectPage(page, w);
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize()));
    }

    @PostMapping("/recharge")
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> recharge(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        BigDecimal amount = RequestValueUtil.toBigDecimal(body.get("amount"));
        if (amount == null) return Result.error("金额不能为空");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return Result.error("金额必须大于0");
        String payMethod = RequestValueUtil.toStringValue(body.get("payMethod"));
        if (payMethod == null || payMethod.trim().isEmpty()) payMethod = "wechat";
        if (!"wechat".equals(payMethod) && !"alipay".equals(payMethod) && !"unionpay".equals(payMethod)) {
            return Result.error("不支持的支付方式");
        }

        RechargePackage matched = rechargePackageMapper.selectOne(
                new LambdaQueryWrapper<RechargePackage>()
                        .eq(RechargePackage::getIsActive, 1)
                        .eq(RechargePackage::getPayAmount, amount)
                        .last("LIMIT 1")
        );
        BigDecimal giftAmount = BigDecimal.ZERO;
        if (matched != null) {
            if (matched.getGiftAmount() != null && matched.getGiftAmount().compareTo(BigDecimal.ZERO) > 0) {
                giftAmount = matched.getGiftAmount();
            } else if (matched.getActualAmount() != null && matched.getActualAmount().compareTo(amount) > 0) {
                giftAmount = matched.getActualAmount().subtract(amount);
            }
        }

        String payMethodName = "wechat".equals(payMethod) ? "微信支付" : ("alipay".equals(payMethod) ? "支付宝" : "云闪付");
        userService.addBalance(userId, amount, "余额充值(" + payMethodName + ")", 1, userId, "recharge", matched != null ? matched.getId() : null);
        if (giftAmount.compareTo(BigDecimal.ZERO) > 0) {
            userService.addBalance(userId, giftAmount, "充值赠送", 1, userId, "recharge", matched.getId());
        }
        userMapper.addTotalRecharge(userId, amount);
        String txPrefix = "wechat".equals(payMethod) ? "WXRC" : ("alipay".equals(payMethod) ? "ALIRC" : "UNRC");
        String payTransactionId = txPrefix + System.currentTimeMillis() + (int) (Math.random() * 1000);

        User user = userService.getById(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("balance", user.getBalance());
        map.put("rechargeAmount", amount);
        map.put("giftAmount", giftAmount);
        map.put("arriveAmount", amount.add(giftAmount));
        map.put("payMethod", payMethod);
        map.put("payTransactionId", payTransactionId);
        map.put("totalRecharge", user.getTotalRecharge());
        return Result.success(map);
    }
}
