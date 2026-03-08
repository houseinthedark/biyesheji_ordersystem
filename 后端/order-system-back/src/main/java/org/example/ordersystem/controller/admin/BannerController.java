package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.ImageStorageService;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Banner;
import org.example.ordersystem.mapper.BannerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/content/banners")
@RequireAdmin
public class BannerController {

    @Autowired
    private BannerMapper bannerMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;
    @Autowired
    private ImageStorageService imageStorageService;

    @GetMapping
    public Result<List<Banner>> getBanners(@RequestParam(required = false) String position) {
        LambdaQueryWrapper<Banner> w = new LambdaQueryWrapper<>();
        if (position != null && !position.isEmpty()) w.eq(Banner::getPosition, position);
        w.orderByAsc(Banner::getSort).orderByAsc(Banner::getId);
        List<Banner> list = bannerMapper.selectList(w);
        for (Banner b : list) {
            b.setImage(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolveBannerImage(b.getImage()),
                    menuImagePathResolver.defaultBannerImage()
            ));
        }
        return Result.success(list);
    }

    @PostMapping
    public Result<Banner> createBanner(@RequestBody Map<String, Object> body) {
        Banner banner = new Banner();
        applyBannerBody(banner, body);
        if (banner.getIsActive() == null) banner.setIsActive(true);
        if (banner.getSort() == null) banner.setSort(0);
        bannerMapper.insert(banner);
        return Result.success(banner);
    }

    @PutMapping("/{id}")
    public Result<Void> updateBanner(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Long pk = Long.parseLong(id);
        Banner banner = bannerMapper.selectById(pk);
        if (banner == null) return Result.error("Banner不存在");
        applyBannerBody(banner, body);
        banner.setId(pk);
        bannerMapper.updateById(banner);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteBanner(@PathVariable String id) {
        Long pk = Long.parseLong(id);
        if (bannerMapper.selectById(pk) == null) return Result.error("Banner不存在");
        bannerMapper.deleteById(pk);
        return Result.success();
    }

    private void applyBannerBody(Banner one, Map<String, Object> body) {
        if (body == null) return;
        if (body.containsKey("title")) one.setTitle(RequestValueUtil.toStringValue(body.get("title")));
        if (body.containsKey("image")) {
            one.setImage(imageStorageService.saveBase64ImageIfNeeded(RequestValueUtil.toStringValue(body.get("image")), "banner"));
        }
        if (body.containsKey("position")) one.setPosition(RequestValueUtil.toStringValue(body.get("position")));
        if (body.containsKey("jumpUrl")) one.setJumpUrl(RequestValueUtil.toStringValue(body.get("jumpUrl")));
        if (body.containsKey("sort")) one.setSort(RequestValueUtil.toInteger(body.get("sort")));
        if (body.containsKey("isActive")) {
            Integer active = RequestValueUtil.toInteger(body.get("isActive"));
            one.setIsActive(active == null ? null : active == 1);
        }
    }
}
