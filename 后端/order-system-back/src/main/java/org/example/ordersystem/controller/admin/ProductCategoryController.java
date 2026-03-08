package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.ImageStorageService;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.entity.ProductCategory;
import org.example.ordersystem.mapper.ProductCategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/products/categories")
@RequireAdmin
public class ProductCategoryController {

    @Autowired
    private ProductCategoryMapper productCategoryMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;
    @Autowired
    private ImageStorageService imageStorageService;

    @GetMapping
    public Result<List<ProductCategory>> getCategories() {
        List<ProductCategory> list = productCategoryMapper.selectList(
                new LambdaQueryWrapper<ProductCategory>().orderByAsc(ProductCategory::getSort));
        for (ProductCategory c : list) {
            c.setIcon(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolveCategoryIcon(c.getName(), c.getIcon()),
                    menuImagePathResolver.defaultCategoryIcon()
            ));
        }
        return Result.success(list);
    }

    @PostMapping
    public Result<Void> createCategory(@RequestBody Map<String, Object> body) {
        ProductCategory category = new ProductCategory();
        applyCategoryBody(category, body);
        if (category.getIsActive() == null) {
            category.setIsActive(1);
        }
        productCategoryMapper.insert(category);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        ProductCategory category = productCategoryMapper.selectById(id);
        if (category == null) return Result.error("分类不存在");
        applyCategoryBody(category, body);
        category.setId(id);
        productCategoryMapper.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        productCategoryMapper.deleteById(id);
        return Result.success();
    }

    private void applyCategoryBody(ProductCategory category, Map<String, Object> body) {
        if (body == null) return;
        if (body.containsKey("name")) category.setName(toStringValue(body.get("name")));
        if (body.containsKey("icon")) {
            category.setIcon(imageStorageService.saveBase64ImageIfNeeded(toStringValue(body.get("icon")), "product-category"));
        }
        if (body.containsKey("sort")) category.setSort(toInteger(body.get("sort")));
        if (body.containsKey("isActive")) category.setIsActive(toInteger(body.get("isActive")));
        if (body.containsKey("productCount")) category.setProductCount(toInteger(body.get("productCount")));
    }

    private String toStringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Integer toInteger(Object value) {
        if (value == null) return null;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Number) return ((Number) value).intValue();
        if (value instanceof Boolean) return ((Boolean) value) ? 1 : 0;
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) return null;
        if ("true".equalsIgnoreCase(s)) return 1;
        if ("false".equalsIgnoreCase(s)) return 0;
        return Integer.parseInt(s);
    }
}
