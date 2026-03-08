package org.example.ordersystem.controller.admin;

import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.WheelConfig;
import org.example.ordersystem.mapper.WheelConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/marketing/wheel-config")
@RequireAdmin
public class WheelConfigController {

    @Autowired
    private WheelConfigMapper wheelConfigMapper;

    @GetMapping
    public Result<WheelConfig> getWheelConfig() {
        List<WheelConfig> list = wheelConfigMapper.selectList(null);
        if (list.isEmpty()) {
            WheelConfig def = new WheelConfig();
            def.setSectors("[]");
            def.setFreeSpins(1);
            def.setCostPerSpin(50);
            def.setShowFakeWinners(1);
            return Result.success(def);
        }
        return Result.success(list.get(0));
    }

    @PutMapping
    public Result<Void> updateWheelConfig(@RequestBody Map<String, Object> body) {
        List<WheelConfig> list = wheelConfigMapper.selectList(null);
        WheelConfig config = list.isEmpty() ? new WheelConfig() : list.get(0);
        if (body != null) {
            if (body.containsKey("sectors")) config.setSectors(RequestValueUtil.toJsonString(body.get("sectors")));
            if (body.containsKey("freeSpins")) config.setFreeSpins(RequestValueUtil.toInteger(body.get("freeSpins")));
            if (body.containsKey("costPerSpin")) config.setCostPerSpin(RequestValueUtil.toInteger(body.get("costPerSpin")));
            if (body.containsKey("showFakeWinners")) config.setShowFakeWinners(RequestValueUtil.toInteger(body.get("showFakeWinners")));
        }
        if (config.getId() != null) wheelConfigMapper.updateById(config);
        else wheelConfigMapper.insert(config);
        return Result.success();
    }
}
