package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.ImageStorageService;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.StoreSettings;
import org.example.ordersystem.mapper.StoreSettingsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/system/store")
@RequireAdmin
public class StoreController {

    @Autowired
    private StoreSettingsMapper storeSettingsMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;
    @Autowired
    private ImageStorageService imageStorageService;

    @GetMapping
    public Result<StoreSettings> getStore() {
        List<StoreSettings> list = storeSettingsMapper.selectList(null);
        if (list.isEmpty()) return Result.success(new StoreSettings());
        StoreSettings store = list.get(0);
        store.setLogo(imageDataUriResolver.normalize(
                menuImagePathResolver.resolveStoreLogo(store.getLogo()),
                menuImagePathResolver.defaultStoreLogo()
        ));
        return Result.success(store);
    }

    @PutMapping
    public Result<Void> updateStore(@RequestBody Map<String, Object> body) {
        List<StoreSettings> list = storeSettingsMapper.selectList(null);
        StoreSettings s = list.isEmpty() ? new StoreSettings() : list.get(0);
        if (body != null) {
            if (body.containsKey("name")) s.setName(RequestValueUtil.toStringValue(body.get("name")));
            if (body.containsKey("logo")) {
                s.setLogo(imageStorageService.saveBase64ImageIfNeeded(RequestValueUtil.toStringValue(body.get("logo")), "store-logo"));
            }
            if (body.containsKey("phone")) s.setPhone(RequestValueUtil.toStringValue(body.get("phone")));
            if (body.containsKey("address")) s.setAddress(RequestValueUtil.toStringValue(body.get("address")));
            if (body.containsKey("businessHours")) s.setBusinessHours(RequestValueUtil.toStringValue(body.get("businessHours")));
            if (body.containsKey("announcement")) s.setAnnouncement(RequestValueUtil.toStringValue(body.get("announcement")));
            if (body.containsKey("onlineServiceEnabled")) {
                Integer enabled = RequestValueUtil.toInteger(body.get("onlineServiceEnabled"));
                s.setOnlineServiceEnabled(enabled == null ? null : enabled == 1);
            }
        }
        if (s.getId() != null) storeSettingsMapper.updateById(s);
        else storeSettingsMapper.insert(s);
        return Result.success();
    }
}
