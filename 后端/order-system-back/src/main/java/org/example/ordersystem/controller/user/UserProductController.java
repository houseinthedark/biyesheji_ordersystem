package org.example.ordersystem.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.entity.Product;
import org.example.ordersystem.entity.ProductCategory;
import org.example.ordersystem.mapper.ProductCategoryMapper;
import org.example.ordersystem.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserProductController {

    @Autowired
    private ProductCategoryMapper productCategoryMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;

    @GetMapping("/categories")
    public Result<List<ProductCategory>> getCategories() {
        List<ProductCategory> list = productCategoryMapper.selectList(
                new LambdaQueryWrapper<ProductCategory>().eq(ProductCategory::getIsActive, 1).orderByAsc(ProductCategory::getSort));
        for (ProductCategory c : list) {
            c.setIcon(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolveCategoryIcon(c.getName(), c.getIcon()),
                    menuImagePathResolver.defaultCategoryIcon()
            ));
        }
        return Result.success(list);
    }

    @GetMapping("/products")
    public Result<List<Product>> getProducts(@RequestParam(required = false) Long categoryId) {
        LambdaQueryWrapper<Product> w = new LambdaQueryWrapper<>();
        w.eq(Product::getIsActive, 1);
        if (categoryId != null) w.eq(Product::getCategoryId, categoryId);
        w.orderByAsc(Product::getSort).orderByAsc(Product::getId);
        List<Product> products = productMapper.selectList(w);
        for (Product p : products) {
            p.setImage(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolveProductImage(p.getName(), p.getImage()),
                    menuImagePathResolver.defaultProductImage()
            ));
        }
        return Result.success(products);
    }

    @GetMapping("/products/{id}")
    public Result<Product> getProduct(@PathVariable Long id) {
        Product p = productMapper.selectById(id);
        if (p == null || (p.getIsActive() != null && p.getIsActive() == 0)) return Result.error("商品不存在或已下架");
        p.setImage(imageDataUriResolver.normalize(
                menuImagePathResolver.resolveProductImage(p.getName(), p.getImage()),
                menuImagePathResolver.defaultProductImage()
        ));
        return Result.success(p);
    }
}
