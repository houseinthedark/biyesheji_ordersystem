package org.example.ordersystem.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ordersystem.common.PageQuery;
import org.example.ordersystem.common.PageResult;
import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.util.RequestValueUtil;
import org.example.ordersystem.entity.Review;
import org.example.ordersystem.mapper.ReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/reviews")
@RequireAdmin
public class ReviewController {

    @Autowired
    private ReviewMapper reviewMapper;

    @GetMapping
    public Result<PageResult<Review>> getReviews(PageQuery pageQuery,
                                                 @RequestParam(required = false) Integer rating,
                                                 @RequestParam(required = false) Boolean isFeatured) {
        Page<Review> page = new Page<>(pageQuery.getPage(), pageQuery.getPageSize());
        LambdaQueryWrapper<Review> w = new LambdaQueryWrapper<>();
        if (rating != null) w.eq(Review::getRating, rating);
        if (isFeatured != null) w.eq(Review::getIsFeatured, isFeatured ? 1 : 0);
        w.orderByDesc(Review::getCreatedAt);
        Page<Review> result = reviewMapper.selectPage(page, w);
        PageResult<Review> pr = new PageResult<>(result.getRecords(), result.getTotal(), pageQuery.getPage(), pageQuery.getPageSize());
        return Result.success(pr);
    }

    @PutMapping("/{id}/reply")
    public Result<Void> replyReview(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Review r = reviewMapper.selectById(id);
        if (r == null) return Result.error("评价不存在");
        r.setReply(RequestValueUtil.toStringValue(body != null ? body.get("reply") : null));
        reviewMapper.updateById(r);
        return Result.success();
    }

    @PutMapping("/{id}/featured")
    public Result<Void> setFeatured(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Review r = reviewMapper.selectById(id);
        if (r == null) return Result.error("评价不存在");
        Integer featured = RequestValueUtil.toInteger(body != null ? body.get("isFeatured") : null);
        r.setIsFeatured(featured != null && featured == 1 ? 1 : 0);
        reviewMapper.updateById(r);
        return Result.success();
    }
}
