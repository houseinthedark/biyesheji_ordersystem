package org.example.ordersystem.controller.admin;

import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.ReferralConfig;
import org.example.ordersystem.mapper.ReferralConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/marketing/referral-config")
@RequireAdmin
public class ReferralConfigController {
    @Autowired
    private ReferralConfigMapper referralConfigMapper;

    @GetMapping
    public Result<ReferralConfig> getReferralConfig() {
        List<ReferralConfig> list = referralConfigMapper.selectList(null);
        if (list.isEmpty()) {
            ReferralConfig def = new ReferralConfig();
            def.setInviterRewardType("points");
            def.setInviterRewardValue(50);
            def.setInviteeRewardCouponIds("[]");
            def.setIsActive(1);
            return Result.success(def);
        }
        return Result.success(list.get(0));
    }

    @PutMapping
    public Result<Void> updateReferralConfig(@RequestBody Map<String, Object> body) {
        List<ReferralConfig> list = referralConfigMapper.selectList(null);
        ReferralConfig config = list.isEmpty() ? new ReferralConfig() : list.get(0);
        if (body != null) {
            if (body.containsKey("inviterRewardType")) config.setInviterRewardType(RequestValueUtil.toStringValue(body.get("inviterRewardType")));
            if (body.containsKey("inviterRewardValue")) config.setInviterRewardValue(RequestValueUtil.toInteger(body.get("inviterRewardValue")));
            if (body.containsKey("inviterRewardCouponId")) config.setInviterRewardCouponId(RequestValueUtil.toLong(body.get("inviterRewardCouponId")));
            if (body.containsKey("inviteeRewardCouponIds")) config.setInviteeRewardCouponIds(RequestValueUtil.toJsonString(body.get("inviteeRewardCouponIds")));
            if (body.containsKey("isActive")) config.setIsActive(RequestValueUtil.toInteger(body.get("isActive")));
        }
        if (config.getId() != null) referralConfigMapper.updateById(config);
        else referralConfigMapper.insert(config);
        return Result.success();
    }
}
