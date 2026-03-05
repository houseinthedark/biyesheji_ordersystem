package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.entity.Agreement;
import org.example.ordersystem.entity.Banner;
import org.example.ordersystem.entity.MemberLevelConfig;
import org.example.ordersystem.entity.PointsProduct;
import org.example.ordersystem.entity.RechargePackage;
import org.example.ordersystem.entity.StoreSettings;
import org.example.ordersystem.entity.WheelConfig;
import org.example.ordersystem.mapper.AgreementMapper;
import org.example.ordersystem.mapper.BannerMapper;
import org.example.ordersystem.mapper.MemberLevelConfigMapper;
import org.example.ordersystem.mapper.PointsProductMapper;
import org.example.ordersystem.mapper.RechargePackageMapper;
import org.example.ordersystem.mapper.StoreSettingsMapper;
import org.example.ordersystem.mapper.WheelConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserPublicController {

    @Autowired
    private BannerMapper bannerMapper;
    @Autowired
    private StoreSettingsMapper storeSettingsMapper;
    @Autowired
    private AgreementMapper agreementMapper;
    @Autowired
    private MemberLevelConfigMapper memberLevelConfigMapper;
    @Autowired
    private RechargePackageMapper rechargePackageMapper;
    @Autowired
    private WheelConfigMapper wheelConfigMapper;
    @Autowired
    private PointsProductMapper pointsProductMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;

    @GetMapping("/banners")
    public Result<List<Banner>> banners(@RequestParam(required = false) String position) {
        LambdaQueryWrapper<Banner> w = new LambdaQueryWrapper<>();
        w.eq(Banner::getIsActive, 1);
        if (position != null && !position.isEmpty()) w.eq(Banner::getPosition, position);
        w.orderByAsc(Banner::getSort).orderByAsc(Banner::getId);
        List<Banner> list = bannerMapper.selectList(w);
        for (Banner b : list) {
            b.setImage(imageDataUriResolver.normalize(b.getImage()));
        }
        return Result.success(list);
    }

    @GetMapping("/store")
    public Result<StoreSettings> store() {
        List<StoreSettings> list = storeSettingsMapper.selectList(null);
        if (list.isEmpty()) return Result.success(new StoreSettings());
        StoreSettings store = list.get(0);
        store.setLogo(imageDataUriResolver.normalize(store.getLogo()));
        return Result.success(store);
    }

    @GetMapping("/agreements")
    public Result<List<Agreement>> agreements() {
        return Result.success(agreementMapper.selectList(null));
    }

    @GetMapping("/agreements/{key}")
    public Result<Agreement> agreementByKey(@PathVariable String key) {
        List<Agreement> list = agreementMapper.selectList(new LambdaQueryWrapper<Agreement>().eq(Agreement::getKey, key));
        if (list.isEmpty()) return Result.error("协议不存在");
        return Result.success(list.get(0));
    }

    @GetMapping("/level-configs")
    public Result<List<MemberLevelConfig>> levelConfigs() {
        List<MemberLevelConfig> list = memberLevelConfigMapper.selectList(new LambdaQueryWrapper<MemberLevelConfig>().orderByAsc(MemberLevelConfig::getLevel));
        for (MemberLevelConfig c : list) {
            c.setCardBgImage(imageDataUriResolver.normalize(c.getCardBgImage()));
        }
        return Result.success(list);
    }

    @GetMapping("/recharge-packages")
    public Result<List<RechargePackage>> rechargePackages() {
        return Result.success(rechargePackageMapper.selectList(new LambdaQueryWrapper<RechargePackage>().eq(RechargePackage::getIsActive, 1).orderByAsc(RechargePackage::getSort)));
    }

    @GetMapping("/wheel-config")
    public Result<WheelConfig> wheelConfig() {
        List<WheelConfig> list = wheelConfigMapper.selectList(null);
        if (list.isEmpty()) return Result.success(new WheelConfig());
        return Result.success(list.get(0));
    }

    @GetMapping("/points-products")
    public Result<List<PointsProduct>> pointsProducts() {
        List<PointsProduct> list = pointsProductMapper.selectList(new LambdaQueryWrapper<PointsProduct>().eq(PointsProduct::getIsActive, 1).orderByDesc(PointsProduct::getCreatedAt));
        for (PointsProduct p : list) {
            p.setImage(imageDataUriResolver.normalize(p.getImage()));
        }
        return Result.success(list);
    }
}
