package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.ImageStorageService;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.PointsProduct;
import org.example.ordersystem.mapper.PointsProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/marketing/points-products")
@RequireAdmin
public class PointsProductController {
    @Autowired
    private PointsProductMapper pointsProductMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;
    @Autowired
    private ImageStorageService imageStorageService;

    @GetMapping
    public Result<PageResult<PointsProduct>> getPointsProducts(PageQuery pageQuery) {
        Page<PointsProduct> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<PointsProduct> w = new LambdaQueryWrapper<>();
        w.orderByDesc(PointsProduct::getCreatedAt);
        Page<PointsProduct> result = pointsProductMapper.selectPage(page, w);
        for (PointsProduct p : result.getRecords()) {
            p.setImage(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolvePointsProductImage(p.getImage()),
                    menuImagePathResolver.defaultPointsProductImage()
            ));
        }
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize()));
    }

    @PostMapping
    public Result<Void> createPointsProduct(@RequestBody Map<String, Object> body) {
        PointsProduct product = new PointsProduct();
        applyBody(product, body);
        if (product.getIsActive() == null) product.setIsActive(1);
        pointsProductMapper.insert(product);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updatePointsProduct(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        PointsProduct product = pointsProductMapper.selectById(id);
        if (product == null) return Result.error("积分商品不存在");
        applyBody(product, body);
        product.setId(id);
        pointsProductMapper.updateById(product);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePointsProduct(@PathVariable Long id) {
        pointsProductMapper.deleteById(id);
        return Result.success();
    }

    private void applyBody(PointsProduct product, Map<String, Object> body) {
        if (body == null) return;
        if (body.containsKey("name")) product.setName(RequestValueUtil.toStringValue(body.get("name")));
        if (body.containsKey("image")) {
            product.setImage(imageStorageService.saveBase64ImageIfNeeded(RequestValueUtil.toStringValue(body.get("image")), "points-product"));
        }
        if (body.containsKey("type")) product.setType(RequestValueUtil.toStringValue(body.get("type")));
        if (body.containsKey("relatedCouponId")) product.setRelatedCouponId(RequestValueUtil.toLong(body.get("relatedCouponId")));
        if (body.containsKey("relatedProductId")) product.setRelatedProductId(RequestValueUtil.toLong(body.get("relatedProductId")));
        if (body.containsKey("pointsPrice")) product.setPointsPrice(RequestValueUtil.toInteger(body.get("pointsPrice")));
        if (body.containsKey("cashPrice")) product.setCashPrice(RequestValueUtil.toBigDecimal(body.get("cashPrice")));
        if (body.containsKey("originalPrice")) product.setOriginalPrice(RequestValueUtil.toBigDecimal(body.get("originalPrice")));
        if (body.containsKey("stock")) product.setStock(RequestValueUtil.toInteger(body.get("stock")));
        if (body.containsKey("limitPerUser")) product.setLimitPerUser(RequestValueUtil.toInteger(body.get("limitPerUser")));
        if (body.containsKey("version")) product.setVersion(RequestValueUtil.toInteger(body.get("version")));
        if (body.containsKey("isActive")) product.setIsActive(RequestValueUtil.toInteger(body.get("isActive")));
        if ("coupon".equals(product.getType())) {
            product.setRelatedProductId(null);
        } else if ("physical".equals(product.getType())) {
            product.setRelatedCouponId(null);
        }
    }
}
