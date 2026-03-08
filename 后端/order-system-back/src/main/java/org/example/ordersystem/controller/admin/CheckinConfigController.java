package org.example.ordersystem.controller.admin;

import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.CheckinConfig;
import org.example.ordersystem.mapper.CheckinConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/marketing/checkin-config")
@RequireAdmin
public class CheckinConfigController {

    @Autowired
    private CheckinConfigMapper checkinConfigMapper;

    @GetMapping
    public Result<CheckinConfig> getCheckinConfig() {
        List<CheckinConfig> list = checkinConfigMapper.selectList(null);
        if (list.isEmpty()) {
            CheckinConfig def = new CheckinConfig();
            def.setCycleType("weekly");
            def.setRules("[]");
            def.setAllowMakeup(1);
            def.setMakeupCost(20);
            return Result.success(def);
        }
        return Result.success(list.get(0));
    }

    @PutMapping
    public Result<Void> updateCheckinConfig(@RequestBody Map<String, Object> body) {
        List<CheckinConfig> list = checkinConfigMapper.selectList(null);
        CheckinConfig config = list.isEmpty() ? new CheckinConfig() : list.get(0);
        if (body != null) {
            if (body.containsKey("cycleType")) config.setCycleType(RequestValueUtil.toStringValue(body.get("cycleType")));
            if (body.containsKey("rules")) config.setRules(RequestValueUtil.toJsonString(body.get("rules")));
            if (body.containsKey("allowMakeup")) config.setAllowMakeup(RequestValueUtil.toInteger(body.get("allowMakeup")));
            if (body.containsKey("makeupCost")) config.setMakeupCost(RequestValueUtil.toInteger(body.get("makeupCost")));
        }
        if (config.getId() != null) checkinConfigMapper.updateById(config);
        else checkinConfigMapper.insert(config);
        return Result.success();
    }
}
