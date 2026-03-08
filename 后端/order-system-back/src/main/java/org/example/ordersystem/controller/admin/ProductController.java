package org.example.ordersystem.controller.admin;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.ImageDataUriResolver;
import org.example.ordersystem.common.util.ImageStorageService;
import org.example.ordersystem.common.util.MenuImagePathResolver;
import org.example.ordersystem.entity.Product;
import org.example.ordersystem.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/products")
@RequireAdmin
public class ProductController {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private ImageDataUriResolver imageDataUriResolver;
    @Autowired
    private MenuImagePathResolver menuImagePathResolver;
    @Autowired
    private ImageStorageService imageStorageService;

    @GetMapping
    public Result<PageResult<Product>> getProducts(PageQuery pageQuery,
                                                   @RequestParam(required = false) Long categoryId,
                                                   @RequestParam(required = false) String name,
                                                   @RequestParam(required = false) Boolean isActive) {
        Page<Product> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<Product> w = new LambdaQueryWrapper<>();
        if (categoryId != null) w.eq(Product::getCategoryId, categoryId);
        if (name != null && !name.isEmpty()) w.like(Product::getName, name);
        if (isActive != null) w.eq(Product::getIsActive, isActive ? 1 : 0);
        w.orderByAsc(Product::getSort).orderByDesc(Product::getCreatedAt);
        Page<Product> result = productMapper.selectPage(page, w);
        for (Product p : result.getRecords()) {
            p.setImage(imageDataUriResolver.normalize(
                    menuImagePathResolver.resolveProductImage(p.getName(), p.getImage()),
                    menuImagePathResolver.defaultProductImage()
            ));
        }
        PageResult<Product> pr = new PageResult<>(result.getRecords(), result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize());
        return Result.success(pr);
    }

    @GetMapping("/{id}")
    public Result<Product> getProduct(@PathVariable Long id) {
        Product p = productMapper.selectById(id);
        if (p == null) return Result.error("商品不存在");
        p.setImage(imageDataUriResolver.normalize(
                menuImagePathResolver.resolveProductImage(p.getName(), p.getImage()),
                menuImagePathResolver.defaultProductImage()
        ));
        return Result.success(p);
    }

    @PostMapping
    public Result<Void> createProduct(@RequestBody Map<String, Object> body) {
        Product product = new Product();
        applyProductBody(product, body);
        if (product.getIsActive() == null) {
            product.setIsActive(1);
        }
        productMapper.insert(product);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateProduct(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Product product = productMapper.selectById(id);
        if (product == null) return Result.error("商品不存在");
        applyProductBody(product, body);
        product.setId(id);
        productMapper.updateById(product);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productMapper.deleteById(id);
        return Result.success();
    }

    @PutMapping("/{id}/stock")
    public Result<Void> updateStock(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Product p = productMapper.selectById(id);
        if (p == null) return Result.error("商品不存在");
        if (body != null && body.containsKey("stock")) p.setStock(toInteger(body.get("stock")));
        productMapper.updateById(p);
        return Result.success();
    }

    @PutMapping("/{id}/active")
    public Result<Void> setActive(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Product p = productMapper.selectById(id);
        if (p == null) return Result.error("商品不存在");
        Integer active = toInteger(body != null ? body.get("isActive") : null);
        if (active == null) return Result.error("isActive 参数不能为空");
        active = active == 1 ? 1 : 0;
        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, id)
                .set(Product::getIsActive, active));
        return Result.success();
    }

    private void applyProductBody(Product product, Map<String, Object> body) {
        if (body == null) return;
        if (body.containsKey("categoryId")) product.setCategoryId(toLong(body.get("categoryId")));
        if (body.containsKey("name")) product.setName(toStringValue(body.get("name")));
        if (body.containsKey("image")) {
            product.setImage(imageStorageService.saveBase64ImageIfNeeded(toStringValue(body.get("image")), "product"));
        }
        if (body.containsKey("images")) product.setImages(toJsonString(body.get("images")));
        if (body.containsKey("description")) product.setDescription(toStringValue(body.get("description")));
        if (body.containsKey("originalPrice")) product.setOriginalPrice(toBigDecimal(body.get("originalPrice")));
        if (body.containsKey("currentPrice")) product.setCurrentPrice(toBigDecimal(body.get("currentPrice")));
        if (body.containsKey("specs")) product.setSpecs(toJsonString(body.get("specs")));
        if (body.containsKey("extras")) product.setExtras(toJsonString(body.get("extras")));
        if (body.containsKey("stock")) product.setStock(toInteger(body.get("stock")));
        if (body.containsKey("sales")) product.setSales(toInteger(body.get("sales")));
        if (body.containsKey("version")) product.setVersion(toInteger(body.get("version")));
        if (body.containsKey("isActive")) product.setIsActive(toInteger(body.get("isActive")));
        if (body.containsKey("sort")) product.setSort(toInteger(body.get("sort")));
    }

    private String toJsonString(Object value) {
        if (value == null) return null;
        if (value instanceof String) return (String) value;
        try {
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return String.valueOf(value);
        }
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

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Long) return (Long) value;
        if (value instanceof Number) return ((Number) value).longValue();
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) return null;
        return Long.parseLong(s);
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return null;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Number) return BigDecimal.valueOf(((Number) value).doubleValue());
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) return null;
        return new BigDecimal(s);
    }
}
